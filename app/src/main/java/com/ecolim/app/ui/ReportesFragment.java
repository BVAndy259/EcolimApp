package com.ecolim.app.ui;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ecolim.app.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportesFragment extends Fragment {
    private TextInputEditText etFechaInicio, etFechaFin;
    private Spinner spinnerFiltroTipo;
    private TextView tvResultadoRegistros, tvResultadoKg;
    private BarChart barChart;
    private DatabaseReference dbRef;
    private String uidActual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reportes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etFechaInicio = view.findViewById(R.id.etFechaInicio);
        etFechaFin = view.findViewById(R.id.etFechaFin);
        spinnerFiltroTipo = view.findViewById(R.id.spinnerFiltroTipo);
        tvResultadoRegistros = view.findViewById(R.id.tvResultadoRegistros);
        tvResultadoKg = view.findViewById(R.id.tvResultadoKg);
        barChart = view.findViewById(R.id.barChart);
        MaterialButton btnGenerar = view.findViewById(R.id.btnGenerarReporte);

        dbRef = FirebaseDatabase.getInstance().getReference("registros");
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        uidActual = user.getUid();

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.tipos_residuo_filtro, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltroTipo.setAdapter(adapter);

        etFechaInicio.setOnClickListener(v -> mostrarDatePicker(etFechaInicio));
        etFechaFin.setOnClickListener(v -> mostrarDatePicker(etFechaFin));

        btnGenerar.setOnClickListener(v -> generarReporte());
    }

    private void mostrarDatePicker(TextInputEditText campo) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(requireContext(),
                (dp, year, month, day) -> {
                    String fecha = String.format(Locale.getDefault(), "%02d/%02d/%d", day, month + 1, year);
                    campo.setText(fecha);
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void generarReporte() {
        String fechaInicio = etFechaInicio.getText() != null ? etFechaInicio.getText().toString().trim() : "";
        String fechaFin = etFechaFin.getText() != null ? etFechaFin.getText().toString().trim() : "";
        String tipoFiltro = spinnerFiltroTipo.getSelectedItem().toString();

        if (fechaInicio.isEmpty() || fechaFin.isEmpty()) {
            Toast.makeText(getContext(), "Selecciona las fechas", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        dbRef.orderByChild("uidTrabajador").equalTo(uidActual)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalRegistros = 0;
                        double totalKg = 0.0;
                        Map<String, Double> kgPorTipo = new HashMap<>();

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            String fecha = ds.child("fecha").getValue(String.class);
                            String tipo = ds.child("tipoResiduo").getValue(String.class);
                            Double kg = ds.child("cantidadKg").getValue(Double.class);

                            if (fecha == null || tipo == null || kg == null) continue;

                            try {
                                Date dFecha = sdf.parse(fecha);
                                Date dInicio = sdf.parse(fechaInicio);
                                Date dFin = sdf.parse(fechaFin);
                                if (dFecha == null || dInicio == null || dFin == null) continue;
                                if (dFecha.before(dInicio) || dFecha.after(dFin)) continue;
                            } catch (ParseException e) { continue; }

                            if (!tipoFiltro.equals("Todos") && !tipo.equals(tipoFiltro)) continue;

                            totalRegistros++;
                            totalKg += kg;
                            Double current = kgPorTipo.get(tipo);
                            kgPorTipo.put(tipo, (current != null ? current : 0.0) + kg);
                        }

                        tvResultadoRegistros.setText(String.valueOf(totalRegistros));
                        tvResultadoKg.setText(String.format(Locale.getDefault(), "%.1f", totalKg));

                        mostrarGrafica(kgPorTipo);
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void mostrarGrafica(Map<String, Double> kgPorTipo) {
        List<BarEntry> entradas = new ArrayList<>();
        List<String> etiquetas = new ArrayList<>();
        int i = 0;

        for (Map.Entry<String, Double> entry : kgPorTipo.entrySet()) {
            entradas.add(new BarEntry(i, entry.getValue().floatValue()));
            etiquetas.add(entry.getKey());
            i++;
        }

        BarDataSet dataSet = new BarDataSet(entradas, "Kg por tipo");
        dataSet.setColor(Color.parseColor("#4ECDC4"));
        dataSet.setValueTextSize(11f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(etiquetas));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextSize(11f);

        barChart.invalidate();
    }
}