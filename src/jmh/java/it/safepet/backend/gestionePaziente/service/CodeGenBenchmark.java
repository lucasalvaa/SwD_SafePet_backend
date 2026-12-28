package it.safepet.backend.gestionePaziente.service;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.DynamicHalt;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH + AMBER del metodo reale GestionePazienteServiceImpl.generaCodice().
 * Misura il costo di generazione del linking code alfanumerico (3 lettere + 5 cifre).
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Thread)
@DynamicHalt(model = "oscnn")
public class CodeGenBenchmark {

    private GestionePazienteServiceImpl service;

    @Setup(Level.Trial)
    public void setup() {
        service = new GestionePazienteServiceImpl();
    }

    @Benchmark
    public void generaCodice(final Blackhole bh) {
        final String code = service.generaCodice();
        bh.consume(code);
    }
}
