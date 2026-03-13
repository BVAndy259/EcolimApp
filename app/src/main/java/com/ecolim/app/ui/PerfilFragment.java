package com.ecolim.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.ecolim.app.LoginActivity;
import com.ecolim.app.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class PerfilFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvPerfilNombre = view.findViewById(R.id.tvPerfilNombre);
        TextView tvPerfilRol = view.findViewById(R.id.tvPerfilRol);
        TextView tvPerfilEmail = view.findViewById(R.id.tvPerfilEmail);
        TextView tvPerfilArea = view.findViewById(R.id.tvPerfilArea);
        MaterialButton btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            tvPerfilEmail.setText(user.getEmail());

            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("usuarios").child(user.getUid());

            ref.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String nombre = snapshot.child("nombre").getValue(String.class);
                    String rol = snapshot.child("rol").getValue(String.class);
                    String area = snapshot.child("area").getValue(String.class);
                    if (nombre != null) tvPerfilNombre.setText(nombre);
                    if (rol != null) tvPerfilRol.setText(rol);
                    if (area != null) tvPerfilArea.setText(area);
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
        }

        btnCerrarSesion.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Deseas cerrar sesión?")
                        .setPositiveButton("Sí", (dialog, which) -> {
                            FirebaseAuth.getInstance().signOut();
                            startActivity(new Intent(getActivity(), LoginActivity.class));
                            requireActivity().finish();
                        })
                        .setNegativeButton("No", null)
                        .show());
    }
}