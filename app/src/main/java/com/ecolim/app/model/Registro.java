package com.ecolim.app.model;

public class Registro {
    private String id;
    private String uidTrabajador;
    private String nombreTrabajador;
    private String fecha;
    private String hora;
    private String tipoResiduo;
    private double cantidadKg;
    private String ubicacion;
    private String observaciones;

    public Registro() {}

    public Registro(String uidTrabajador, String nombreTrabajador,
                    String fecha, String hora, String tipoResiduo,
                    double cantidadKg, String ubicacion, String observaciones) {
        this.uidTrabajador = uidTrabajador;
        this.nombreTrabajador = nombreTrabajador;
        this.fecha = fecha;
        this.hora = hora;
        this.tipoResiduo = tipoResiduo;
        this.cantidadKg = cantidadKg;
        this.ubicacion = ubicacion;
        this.observaciones = observaciones;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUidTrabajador() { return uidTrabajador; }
    public void setUidTrabajador(String uidTrabajador) { this.uidTrabajador = uidTrabajador; }

    public String getNombreTrabajador() { return nombreTrabajador; }
    public void setNombreTrabajador(String nombreTrabajador) { this.nombreTrabajador = nombreTrabajador; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getTipoResiduo() { return tipoResiduo; }
    public void setTipoResiduo(String tipoResiduo) { this.tipoResiduo = tipoResiduo; }

    public double getCantidadKg() { return cantidadKg; }
    public void setCantidadKg(double cantidadKg) { this.cantidadKg = cantidadKg; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
