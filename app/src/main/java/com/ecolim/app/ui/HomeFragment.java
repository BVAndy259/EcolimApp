package com.ecolim.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.ecolim.app.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private DatabaseReference dbRef;
    private FirebaseUser currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvSaludo = view.findViewById(R.id.tvSaludo);
        TextView tvFechaHoy = view.findViewById(R.id.tvFechaHoy);
        TextView tvTotalRegistrosHoy = view.findViewById(R.id.tvTotalRegistrosHoy);
        TextView tvTotalKgHoy = view.findViewById(R.id.tvTotalKgHoy);
        MaterialButton btnNuevo = view.findViewById(R.id.btnNuevoRegistroRapido);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        dbRef = FirebaseDatabase.getInstance().getReference();

        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        tvFechaHoy.setText(getString(R.string.fecha_hoy, fechaHoy));

        cargarNombreUsuario(tvSaludo);

        cargarEstadisticasHoy(fechaHoy, tvTotalRegistrosHoy, tvTotalKgHoy);

        btnNuevo.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.nuevoRegistroFragment));
    }

    private void cargarNombreUsuario(TextView tvSaludo) {
        if (currentUser == null) return;
        dbRef.child("usuarios").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String nombre = snapshot.child("nombre").getValue(String.class);
                        if (nombre != null) tvSaludo.setText(getString(R.string.saludo_usuario, nombre));
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void cargarEstadisticasHoy(String fechaHoy, TextView tvTotalRegistrosHoy, TextView tvTotalKgHoy) {
        if (currentUser == null) return;
        dbRef.child("registros")
                .orderByChild("fecha")
                .equalTo(fechaHoy)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalRegistros = 0;
                        double totalKg = 0.0;

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            String uid = ds.child("uidTrabajador").getValue(String.class);
                            if (currentUser.getUid().equals(uid)) {
                                totalRegistros++;
                                Double kg = ds.child("cantidadKg").getValue(Double.class);
                                if (kg != null) totalKg += kg;
                            }
                        }

                        tvTotalRegistrosHoy.setText(String.valueOf(totalRegistros));
                        tvTotalKgHoy.setText(String.format(Locale.getDefault(), "%.1f kg", totalKg));
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
