package cl.duocuc.rinconsur.accesos.config;

import cl.duocuc.rinconsur.accesos.model.Acceso;
import cl.duocuc.rinconsur.accesos.repository.AccesoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Muestras inventadas para ver gráficos en el perfil local. No corre contra Supabase. */
@Component
@ConditionalOnProperty("app.muestras-demo")
public class MuestrasDemo implements CommandLineRunner {

    private final AccesoRepository repository;

    public MuestrasDemo(AccesoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;

        Random random = new Random(1105);
        String[] rangos = {"Joven (<25)", "Adulto (25-60)", "Senior (>60)"};
        String[] generos = {"Hombre", "Mujer", "Otro"};
        ZoneId zona = ZoneId.of("America/Santiago");
        long ahora = System.currentTimeMillis();
        List<Acceso> muestras = new ArrayList<>();

        for (int i = 0; i < 160; i++) {
            long fecha = LocalDate.now(zona).minusDays(random.nextInt(7))
                    .atTime(10 + random.nextInt(11), random.nextInt(60))
                    .atZone(zona).toInstant().toEpochMilli();
            if (fecha > ahora) continue;
            Acceso a = new Acceso();
            a.setAccesoId(1 + random.nextInt(4));
            a.setEsIngreso(random.nextBoolean());
            a.setEsComprador(random.nextInt(100) < 25);
            a.setRangoEtario(rangos[random.nextInt(3)]);
            a.setGenero(generos[random.nextInt(10) == 0 ? 2 : random.nextInt(2)]);
            a.setNumeroAcompanantes(random.nextInt(4));
            a.setTimestamp(fecha);
            a.setUsuarioId(2L);
            muestras.add(a);
        }
        repository.saveAll(muestras);
    }
}
