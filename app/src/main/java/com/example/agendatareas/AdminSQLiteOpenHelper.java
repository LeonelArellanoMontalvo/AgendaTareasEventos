package com.example.agendatareas;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AdminSQLiteOpenHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "agenda_db";
    private static final int DATABASE_VERSION = 1;

    // Constantes para la tabla ESTADOS
    public static final String TABLA_ESTADOS = "estados";
    public static final String COL_ESTADO_ID = "id";
    public static final String COL_ESTADO_NOMBRE = "nombre_estado";

    // Constantes para la tabla TAREAS
    public static final String TABLA_TAREAS = "tareas";
    public static final String COL_TAREA_ID = "id";
    public static final String COL_TAREA_FECHA = "fecha";
    public static final String COL_TAREA_TITULO = "titulo";
    public static final String COL_TAREA_DESCRIPCION = "descripcion";
    public static final String COL_TAREA_LUGAR = "lugar";
    public static final String COL_TAREA_ESTADO_ID = "estado_id"; // Clave foránea

    // Script de creación de la tabla ESTADOS
    private static final String CREATE_TABLA_ESTADOS = "CREATE TABLE " + TABLA_ESTADOS + " (" +
            COL_ESTADO_ID + " INTEGER PRIMARY KEY, " +
            COL_ESTADO_NOMBRE + " TEXT)";

    // Script de creación de la tabla TAREAS (con clave foránea)
    private static final String CREATE_TABLA_TAREAS = "CREATE TABLE " + TABLA_TAREAS + " (" +
            COL_TAREA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_TAREA_FECHA + " TEXT, " +
            COL_TAREA_TITULO + " TEXT, " +
            COL_TAREA_DESCRIPCION + " TEXT, " +
            COL_TAREA_LUGAR + " TEXT, " +
            COL_TAREA_ESTADO_ID + " INTEGER, " +
            "FOREIGN KEY(" + COL_TAREA_ESTADO_ID + ") REFERENCES " + TABLA_ESTADOS + "(" + COL_ESTADO_ID + "))";


    public AdminSQLiteOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Crear las tablas
        db.execSQL(CREATE_TABLA_ESTADOS);
        db.execSQL(CREATE_TABLA_TAREAS);

        // 2. Insertar los estados iniciales (datos estáticos)
        insertarEstadosIniciales(db);
    }

    private void insertarEstadosIniciales(SQLiteDatabase db) {
        // ID 1: Pendiente
        ContentValues values1 = new ContentValues();
        values1.put(COL_ESTADO_ID, 1);
        values1.put(COL_ESTADO_NOMBRE, "Pendiente");
        db.insert(TABLA_ESTADOS, null, values1);

        // ID 2: En Ejecución
        ContentValues values2 = new ContentValues();
        values2.put(COL_ESTADO_ID, 2);
        values2.put(COL_ESTADO_NOMBRE, "En Ejecución");
        db.insert(TABLA_ESTADOS, null, values2);

        // ID 3: Realizado
        ContentValues values3 = new ContentValues();
        values3.put(COL_ESTADO_ID, 3);
        values3.put(COL_ESTADO_NOMBRE, "Realizado");
        db.insert(TABLA_ESTADOS, null, values3);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Permite eliminar y recrear las tablas si se cambia la versión de la base de datos
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_TAREAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_ESTADOS);
        onCreate(db);
    }

    // Método para permitir el manejo de claves foráneas
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            // Habilitar claves foráneas. Es crucial para las relaciones.
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }
}