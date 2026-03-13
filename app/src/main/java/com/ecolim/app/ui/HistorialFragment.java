package com.ecolim.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.ecolim.app.R;
import com.ecolim.app.adapter.RegistroAdapter;
import com.ecolim.app.model.Registro;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class HistorialFragment extends Fragment {
    private RegistroAdapter adapter;
    private final List<Registro> listaCompleta = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_historial, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerRegistros);
        TextInputEditText etBuscar = view.findViewById(R.id.etBuscar);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RegistroAdapter(getContext(), new ArrayList<>());
        recyclerView.setAdapter(adapter);

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("registros");
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String uidActual = currentUser.getUid();

        dbRef.orderByChild("uidTrabajador").equalTo(uidActual)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        listaCompleta.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Registro r = ds.getValue(Registro.class);
                            if (r != null) {
                                r.setId(ds.getKey());
                                listaCompleta.add(r);
                            }
                        }
                        adapter.actualizarLista(new ArrayList<>(listaCompleta));
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarLista(s.toString());
            }
        });
    }

    private void filtrarLista(String texto) {
        List<Registro> filtrada = new ArrayList<>();
        for (Registro r : listaCompleta) {
            if (r.getTipoResiduo().toLowerCase().contains(texto.toLowerCase()) ||
                    r.getUbicacion().toLowerCase().contains(texto.toLowerCase())) {
                filtrada.add(r);
            }
        }
        adapter.actualizarLista(filtrada);
    }
}