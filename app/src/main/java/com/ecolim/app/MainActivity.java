package com.ecolim.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout drawerLayout;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_home, R.string.nav_home);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) throw new IllegalStateException("NavHostFragment no encontrado");
        navController = navHostFragment.getNavController();
        AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(
                R.id.homeFragment, R.id.nuevoRegistroFragment,
                R.id.historialFragment, R.id.reportesFragment, R.id.perfilFragment)
                .setOpenableLayout(drawerLayout)
                .build();
        NavigationUI.setupWithNavController(toolbar, navController, appBarConfig);

        cargarDatosHeader(navigationView);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void cargarDatosHeader(NavigationView navigationView) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        TextView tvNombre = navigationView.getHeaderView(0).findViewById(R.id.tvNavNombre);
        TextView tvEmail = navigationView.getHeaderView(0).findViewById(R.id.tvNavEmail);
        TextView tvRol = navigationView.getHeaderView(0).findViewById(R.id.tvNavRol);

        tvEmail.setText(user.getEmail());

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("usuarios").child(user.getUid());

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String nombre = snapshot.child("nombre").getValue(String.class);
                    String rol = snapshot.child("rol").getValue(String.class);
                    if (nombre != null) tvNombre.setText(nombre);
                    if (rol != null) tvRol.setText(rol);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            navController.navigate(R.id.homeFragment);
        } else if (id == R.id.nav_nuevo_registro) {
            navController.navigate(R.id.nuevoRegistroFragment);
        } else if (id == R.id.nav_historial) {
            navController.navigate(R.id.historialFragment);
        } else if (id == R.id.nav_reportes) {
            navController.navigate(R.id.reportesFragment);
        } else if (id == R.id.nav_perfil) {
            navController.navigate(R.id.perfilFragment);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}