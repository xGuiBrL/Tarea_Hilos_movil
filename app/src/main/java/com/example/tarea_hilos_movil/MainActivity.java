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
    private volatile boolean slotAEnUso = true;
    private volatile boolean slotBEnUso = true;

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
                new Conductor("Tardio","Suzuki Swift","6453PDF","OCUPADO","45364",R.drawable.tardi),
                new Conductor("Santiago","Gol","3422SDJF","DISPONIBLE","3453",R.drawable.santiago),
                new Conductor("Luifer","Suzuki Swift","7654HJK","OCUPADO","67876",R.drawable.luifer),
                new Conductor("Andres","Gac","6398HSA","DISPONIBLE","56765",R.drawable.andres),
                new Conductor("Guilherme","Toyota FJ Cruiser","2934JFS","DISPONIBLE","45364",R.drawable.guille)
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
        if (slotAEnUso) {
            int segundos = (int) spnDistancia.getSelectedItem();
            iniciarHiloSlotA(c, segundos);
        } else if (slotBEnUso) {
            int segundos = (int) spnDistancia.getSelectedItem();
            iniciarHiloSlotB(c, segundos);
        } else {
            // Ambos ocupados: devolver conductor a disponible y avisar
            marcarConductor(c, "DISPONIBLE");
            Toast.makeText(this, "Ya hay 2 viajes en curso. Intenta luego.", Toast.LENGTH_SHORT).show();
        }
    }

    private void iniciarHiloSlotA(Conductor c, int segundos) {
        slotAEnUso = false;

        new Thread(() -> {
            int pasos = 100; // progreso 0..100
            int sleepMs = Math.max(20, (segundos * 1000) / pasos);
            int eta = 1 + (int)(Math.random() * 20); // 1-20 minutos

            for (int z=0; z<conductores.size();z++) {
                Conductor cd=conductores.get(z);
                for (int i = 0; i <100 ; i++) {
                    int progreso=i;
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            txtSlotA.setText("Consultando a "+cd.getNombre());
                            pgbSlotA.setProgress(progreso);
                            imgSlotA.setImageResource(cd.getImagen());
                        }
                    });
                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }

                if ("DISPONIBLE".equals(cd.getEstado())) {
                    break;
                }

            }
//            handler.post(() -> {
//                txtSlotA.setText("Slot A: consultando a " + c.getNombre());
//                pgbSlotA.setProgress(0);
//                imgSlotA.setImageResource(c.getImagen());
//            });

            for (int i = 1; i <= pasos; i++) {
                int p = i;
                handler.post(() -> pgbSlotA.setProgress(p));
                try { Thread.sleep(sleepMs); } catch (InterruptedException ignored) {}
            }
            int etaDec=eta;
            for (int i = 0; i <eta ; i++) {

                    etaDec=etaDec-1;
                int finalEtaDec = etaDec;
                handler.post(() -> {
                    txtSlotA.setText(c.getNombre() + " (" + c.getAuto() + " • " + c.getPlaca() + ") va en camino. Llega en: " + finalEtaDec + " min");
                    imgSlotA.setImageResource(c.getImagen());
                });
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            int tiempoFaltante=segundos;
            for (int i = 0; i <segundos ; i++) {
                tiempoFaltante=tiempoFaltante-1;
                int tiempoFaltanaM=tiempoFaltante;
                int progreso=i;
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        txtSlotA.setText("Carrera en curso, tiempo pendiente: "+tiempoFaltanaM);
                        pgbSlotA.setProgress(progreso);

                    }
                });
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

            }
            handler.post(new Runnable() {
                @Override
                public void run() {
                 txtSlotA.setText("Carrera Finalizada");
                 pgbSlotA.setProgress(100);
                 c.setEstado("DISPONIBLE");
                }
            });
            slotAEnUso = true;
        }).start();
    }

    private void iniciarHiloSlotB(Conductor c, int segundos) {
        slotBEnUso = false;

        new Thread(() -> {
            int pasos = 100; // progreso 0..100
            int sleepMs = Math.max(20, (segundos * 1000) / pasos);
            int eta = 1 + (int) (Math.random() * 20); // 1-20 minutos

            // Fase 1: animación consultando a cada conductor (igual que Slot A)
            for (int z = 0; z < conductores.size(); z++) {
                Conductor cd = conductores.get(z);
                for (int i = 0; i < 100; i++) {
                    int progreso = i;
                    handler.post(() -> {
                        txtSlotB.setText("Consultando a " + cd.getNombre());
                        pgbSlotB.setProgress(progreso);
                        imgSlotB.setImageResource(cd.getImagen());
                    });
                    try { Thread.sleep(20); } catch (InterruptedException e) { throw new RuntimeException(e); }
                }
                if ("DISPONIBLE".equals(cd.getEstado())) {
                    break;
                }
            }

            // Progreso de consulta del slot
            for (int i = 1; i <= pasos; i++) {
                int p = i;
                handler.post(() -> pgbSlotB.setProgress(p));
                try { Thread.sleep(sleepMs); } catch (InterruptedException ignored) {}
            }

            // Fase 2: ETA regresiva (simulada)
            int etaDec = eta;
            for (int i = 0; i < eta; i++) {
                etaDec = etaDec - 1;
                int finalEtaDec = etaDec;
                handler.post(() -> {
                    txtSlotB.setText(
                            c.getNombre() + " (" + c.getAuto() + " • " + c.getPlaca() +
                                    ") va en camino. Llega en: " + finalEtaDec + " min"
                    );
                    imgSlotB.setImageResource(c.getImagen());
                });
                try { Thread.sleep(200); } catch (InterruptedException e) { throw new RuntimeException(e); }
            }

            // Fase 3: carrera en curso (segundos seleccionados)
            int tiempoFaltante = segundos;
            for (int i = 0; i < segundos; i++) {
                tiempoFaltante = tiempoFaltante - 1;
                int tiempoFaltanteM = tiempoFaltante;
                int progreso = i; // mismo criterio que Slot A
                handler.post(() -> {
                    txtSlotB.setText("Carrera en curso, tiempo pendiente: " + tiempoFaltanteM);
                    pgbSlotB.setProgress(progreso);
                });
                try { Thread.sleep(1000); } catch (InterruptedException e) { throw new RuntimeException(e); }
            }

            // Fase 4: finalizar
            handler.post(() -> {
                txtSlotB.setText("Carrera Finalizada");
                pgbSlotB.setProgress(100);
                c.setEstado("DISPONIBLE");
            });

            slotBEnUso = true;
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
