package com.ecolim.app.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ecolim.app.R;
import com.ecolim.app.model.Registro;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NuevoRegistroFragment extends Fragment {
    private Spinner spinnerTipoResiduo;
    private TextInputEditText etCantidadKg, etUbicacion, etFecha, etObservaciones;
    private MaterialButton btnGuardar;
    private ProgressBar progressGuardar;
    private DatabaseReference dbRef;
    private FirebaseUser currentUser;
    private String nombreUsuario = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nuevo_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spinnerTipoResiduo = view.findViewById(R.id.spinnerTipoResiduo);
        etCantidadKg = view.findViewById(R.id.etCantidadKg);
        etUbicacion = view.findViewById(R.id.etUbicacion);
        etFecha = view.findViewById(R.id.etFecha);
        etObservaciones = view.findViewById(R.id.etObservaciones);
        btnGuardar = view.findViewById(R.id.btnGuardarRegistro);
        progressGuardar = view.findViewById(R.id.progressGuardar);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        dbRef = FirebaseDatabase.getInstance().getReference();

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.tipos_residuo, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipoResiduo.setAdapter(adapter);

        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etFecha.setText(fechaHoy);

        etFecha.setOnClickListener(v -> mostrarDatePicker());

        cargarNombreUsuario();

        btnGuardar.setOnClickListener(v -> guardarRegistro());
    }

    private void mostrarDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (datePicker, year, month, day) -> {
                    String fecha = String.format(Locale.getDefault(), "%02d/%02d/%d", day, month + 1, year);
                    etFecha.setText(fecha);
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void cargarNombreUsuario() {
        if (currentUser == null) return;
        dbRef.child("usuarios").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String nombre = snapshot.child("nombre").getValue(String.class);
                        if (nombre != null) nombreUsuario = nombre;
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void guardarRegistro() {
        String tipoResiduo = spinnerTipoResiduo.getSelectedItem().toString();
        String cantidadStr = etCantidadKg.getText() != null ? etCantidadKg.getText().toString().trim() : "";
        String ubicacion = etUbicacion.getText() != null ? etUbicacion.getText().toString().trim() : "";
        String fecha = etFecha.getText() != null ? etFecha.getText().toString().trim() : "";
        String observaciones = etObservaciones.getText() != null ? etObservaciones.getText().toString().trim() : "";

        if (tipoResiduo.equals("Seleccionar tipo...")) {
            Toast.makeText(getContext(), "Selecciona un tipo de residuo", Toast.LENGTH_SHORT).show();
            return;
        }
        if (cantidadStr.isEmpty()) {
            etCantidadKg.setError("Campo obligatorio");
            return;
        }
        if (ubicacion.isEmpty()) {
            etUbicacion.setError("Campo obligatorio");
            return;
        }

        double cantidadKg = Double.parseDouble(cantidadStr);
        String hora = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        Registro registro = new Registro(
                currentUser.getUid(), nombreUsuario,
                fecha, hora, tipoResiduo,
                cantidadKg, ubicacion, observaciones);

        btnGuardar.setEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        String pushId = dbRef.child("registros").push().getKey();
        if (pushId == null) {
            progressGuardar.setVisibility(View.GONE);
            btnGuardar.setEnabled(true);
            Toast.makeText(getContext(), "Error al generar ID del registro", Toast.LENGTH_SHORT).show();
            return;
        }
        dbRef.child("registros").child(pushId).setValue(registro)
                .addOnSuccessListener(aVoid -> {
                    progressGuardar.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);
                    Toast.makeText(getContext(), "Registro guardado correctamente", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                })
                .addOnFailureListener(e -> {
                    progressGuardar.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);
                    Toast.makeText(getContext(), "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void limpiarFormulario() {
        spinnerTipoResiduo.setSelection(0);
        etCantidadKg.setText("");
        etUbicacion.setText("");
        etObservaciones.setText("");
        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etFecha.setText(fechaHoy);
    }
}