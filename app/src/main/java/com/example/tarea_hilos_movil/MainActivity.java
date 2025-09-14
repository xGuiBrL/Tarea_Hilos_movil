package com.example.tarea_hilos_movil;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tarea_hilos_movil.Models.Conductor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // UI
    private Spinner spnDistancia;
    private Button btnCarrera;

    // Slot A
    private TextView txtSlotA;
    private ProgressBar pgbSlotA;
    private ImageView imgSlotA;

    // Slot B
    private TextView txtSlotB;
    private ProgressBar pgbSlotB;
    private ImageView imgSlotB;

    // Estado de slots
    private volatile boolean slotAEnUso = false;
    private volatile boolean slotBEnUso = false;

    // Concurrencia UI
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Datos
    private final Integer[] tiempoSpinner = {5, 10, 15, 20};
    private List<Conductor> conductores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Conductores
        conductores = new ArrayList<>(Arrays.asList(
                new Conductor("Tardio","Suzuki Swift","6453PDF","DISPONIBLE","45364",R.drawable.tardi),
                new Conductor("Santiago","Gol","3422SDJF","DISPONIBLE","3453",R.drawable.santiago),
                new Conductor("Guilherme","Toyota FJ Cruiser","2934JFS","DISPONIBLE","45364",R.drawable.guille),
                new Conductor("Andres","Gac","6398HSA","DISPONIBLE","56765",R.drawable.andres),
                new Conductor("Luifer","Suzuki Swift","7654HJK","DISPONIBLE","67876",R.drawable.luifer)
        ));

        // Referencias UI
        spnDistancia = findViewById(R.id.spnDistancia);
        btnCarrera   = findViewById(R.id.btnCarrera);

        txtSlotA = findViewById(R.id.txtSlotA);
        pgbSlotA = findViewById(R.id.pgbSlotA);
        imgSlotA = findViewById(R.id.imgSlotA);
        pgbSlotA.setMax(100);

        txtSlotB = findViewById(R.id.txtSlotB);
        pgbSlotB = findViewById(R.id.pgbSlotB);
        imgSlotB = findViewById(R.id.imgSlotB);
        pgbSlotB.setMax(100);

        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, tiempoSpinner);
        spnDistancia.setAdapter(adapter);

        btnCarrera.setOnClickListener(v -> solicitarCarrera());
    }

    // Lógica

    private void solicitarCarrera() {
        // ¿Queda algún conductor disponible?
        Conductor c = tomarConductorDisponible();
        if (c == null) {
            Toast.makeText(this, "No hay conductores disponibles.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Elegir slot libre (máx 2 a la vez)
        if (!slotAEnUso) {
            int segundos = (int) spnDistancia.getSelectedItem();
            iniciarHiloSlotA(c, segundos);
        } else if (!slotBEnUso) {
            int segundos = (int) spnDistancia.getSelectedItem();
            iniciarHiloSlotB(c, segundos);
        } else {
            // Ambos ocupados: devolver conductor a disponible y avisar
            marcarConductor(c, "DISPONIBLE");
            Toast.makeText(this, "Ya hay 2 viajes en curso. Intenta luego.", Toast.LENGTH_SHORT).show();
        }
    }

    private void iniciarHiloSlotA(Conductor c, int segundos) {
        slotAEnUso = true;

        new Thread(() -> {
            int pasos = 100; // progreso 0..100
            int sleepMs = Math.max(20, (segundos * 1000) / pasos);
            int eta = 1 + (int)(Math.random() * 20); // 1-20 minutos

            handler.post(() -> {
                txtSlotA.setText("Slot A: consultando a " + c.getNombre());
                pgbSlotA.setProgress(0);
                imgSlotA.setImageResource(c.getImagen());
            });

            for (int i = 1; i <= pasos; i++) {
                int p = i;
                handler.post(() -> pgbSlotA.setProgress(p));
                try { Thread.sleep(sleepMs); } catch (InterruptedException ignored) {}
            }

            handler.post(() -> {
                txtSlotA.setText(c.getNombre()+" ("+c.getAuto()+" • "+c.getPlaca()+") va en camino. Llega en: "+eta+" min");
                pgbSlotA.setProgress(100);
                imgSlotA.setImageResource(c.getImagen());
            });

            // El conductor queda OCUPADO. Solo liberamos el slot visual.
            handler.postDelayed(() -> {
                slotAEnUso = false;
                if (!existeConductorDisponible()) {
                    Toast.makeText(MainActivity.this, "Ya no hay conductores disponibles.", Toast.LENGTH_SHORT).show();
                }
            }, 300);
        }).start();
    }

    private void iniciarHiloSlotB(Conductor c, int segundos) {
        slotBEnUso = true;

        new Thread(() -> {
            int pasos = 100;
            int sleepMs = Math.max(20, (segundos * 1000) / pasos);
            int eta = 1 + (int)(Math.random() * 20);

            handler.post(() -> {
                txtSlotB.setText("Slot B: consultando a " + c.getNombre());
                pgbSlotB.setProgress(0);
                imgSlotB.setImageResource(c.getImagen());
            });

            for (int i = 1; i <= pasos; i++) {
                int p = i;
                handler.post(() -> pgbSlotB.setProgress(p));
                try { Thread.sleep(sleepMs); } catch (InterruptedException ignored) {}
            }

            handler.post(() -> {
                txtSlotB.setText(c.getNombre()+" ("+c.getAuto()+" • "+c.getPlaca()+") va en camino. Llega en: "+eta+" min");
                pgbSlotB.setProgress(100);
                imgSlotB.setImageResource(c.getImagen());
            });

            handler.postDelayed(() -> {
                slotBEnUso = false;
                if (!existeConductorDisponible()) {
                    Toast.makeText(MainActivity.this, "Ya no hay conductores disponibles.", Toast.LENGTH_SHORT).show();
                }
            }, 300);
        }).start();
    }

    //Manejo de estado de conductores
    private  Conductor tomarConductorDisponible() {
        for (Conductor c : conductores) {
            if ("DISPONIBLE".equals(c.getEstado())) { // Usar equals
                c.setEstado("OCUPADO");
                return c;
            }
        }
        return null;
    }

    private  void marcarConductor(Conductor c, String estado) {
        c.setEstado(estado);
    }

    private  boolean existeConductorDisponible() {
        for (Conductor c : conductores) {
            if ("DISPONIBLE".equals(c.getEstado())) return true;
        }
        return false;
    }
}
