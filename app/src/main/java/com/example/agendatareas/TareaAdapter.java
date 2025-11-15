package com.example.agendatareas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private final Context context;
    private List<Tarea> listaTareas;
    private final OnTareaInteractionListener listener;

    public interface OnTareaInteractionListener {
        void onEstadoChange(int tareaId, int estadoActualId);
        void onShowDescription(String titulo, String descripcion, String lugar);
    }

    public TareaAdapter(Context context, List<Tarea> listaTareas, OnTareaInteractionListener listener) {
        this.context = context;
        this.listaTareas = listaTareas;
        this.listener = listener;
    }

    public void setTareas(List<Tarea> nuevasTareas) {
        this.listaTareas = nuevasTareas;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = listaTareas.get(position);

        String nombreEstado;
        int colorResId;

        switch (tarea.getEstadoId()) {
            case 1:
                nombreEstado = "Pendiente";
                holder.btnCambiarEstado.setText("INICIAR TAREA");
                colorResId = R.color.color_pendiente;
                holder.btnCambiarEstado.setEnabled(true);
                break;
            case 2:
                nombreEstado = "En Ejecución";
                holder.btnCambiarEstado.setText("FINALIZAR TAREA");
                colorResId = R.color.color_error;
                holder.btnCambiarEstado.setEnabled(true);
                break;
            case 3:
                nombreEstado = "Realizado";
                holder.btnCambiarEstado.setText("ARCHIVADO");
                colorResId = R.color.color_archivado;
                holder.btnCambiarEstado.setEnabled(false);
                break;
            default:
                nombreEstado = "Desconocido";
                colorResId = R.color.color_archivado;
                holder.btnCambiarEstado.setEnabled(false);
                break;
        }

        holder.tvItemId.setText("ID: " + tarea.getId());
        holder.tvTitulo.setText(tarea.getTitulo());
        holder.tvDetalle.setText(tarea.getFecha() + " en " + tarea.getLugar());
        holder.tvEstado.setText("Estado: " + nombreEstado);

        holder.btnCambiarEstado.setBackgroundTintList(ContextCompat.getColorStateList(context, colorResId));

        holder.btnCambiarEstado.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEstadoChange(tarea.getId(), tarea.getEstadoId());
            }
        });

        holder.btnVerDescripcion.setOnClickListener(v -> {
            if (listener != null) {
                // Pasamos los detalles necesarios para el diálogo
                listener.onShowDescription(tarea.getTitulo(), tarea.getDescripcion(), tarea.getLugar());
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaTareas.size();
    }

    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemId, tvTitulo, tvDetalle, tvEstado;
        Button btnCambiarEstado, btnVerDescripcion;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemId = itemView.findViewById(R.id.tvItemId);
            tvTitulo = itemView.findViewById(R.id.tvItemTitulo);
            tvDetalle = itemView.findViewById(R.id.tvItemDetalle);
            tvEstado = itemView.findViewById(R.id.tvItemEstado);
            btnCambiarEstado = itemView.findViewById(R.id.btnCambiarEstado);
            btnVerDescripcion = itemView.findViewById(R.id.btnVerDescripcion);
        }
    }
}