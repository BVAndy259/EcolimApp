package com.ecolim.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.ecolim.app.R;
import com.ecolim.app.model.Registro;
import java.util.List;
import java.util.Locale;

public class RegistroAdapter extends RecyclerView.Adapter<RegistroAdapter.ViewHolder> {

    private List<Registro> lista;
    private final Context context;

    public RegistroAdapter(Context context, List<Registro> lista) {
        this.context = context;
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_registro, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Registro registro = lista.get(position);

        holder.tvTipoResiduo.setText(registro.getTipoResiduo());
        holder.tvUbicacion.setText(registro.getUbicacion());
        holder.tvFechaHora.setText(String.format(Locale.getDefault(), "%s - %s",
                registro.getFecha(), registro.getHora()));
        holder.tvCantidadKg.setText(String.format(Locale.getDefault(), "%.1f\nkg",
                registro.getCantidadKg()));

        holder.viewColorTipo.setBackgroundColor(obtenerColorTipo(registro.getTipoResiduo()));
    }

    private int obtenerColorTipo(String tipo) {
        switch (tipo) {
            case "Orgánico":   return ContextCompat.getColor(context, R.color.residuo_organico);
            case "Plástico":   return ContextCompat.getColor(context, R.color.residuo_plastico);
            case "Metal":      return ContextCompat.getColor(context, R.color.residuo_metal);
            case "Vidrio":     return ContextCompat.getColor(context, R.color.residuo_vidrio);
            case "Peligroso":  return ContextCompat.getColor(context, R.color.residuo_peligroso);
            default:           return ContextCompat.getColor(context, R.color.ecolim_mint);
        }
    }

    @SuppressWarnings("NotifyDataSetChanged")
    public void actualizarLista(List<Registro> nuevaLista) {
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() { return lista.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTipoResiduo, tvUbicacion, tvFechaHora, tvCantidadKg;
        View viewColorTipo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTipoResiduo = itemView.findViewById(R.id.tvTipoResiduo);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacion);
            tvFechaHora = itemView.findViewById(R.id.tvFechaHora);
            tvCantidadKg = itemView.findViewById(R.id.tvCantidadKg);
            viewColorTipo = itemView.findViewById(R.id.viewColorTipo);
        }
    }
}