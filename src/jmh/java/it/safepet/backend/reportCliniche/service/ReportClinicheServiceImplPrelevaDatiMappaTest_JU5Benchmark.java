package it.safepet.backend.reportCliniche.service;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.DynamicHalt;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.concurrent.TimeUnit;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectMethod;

/**
 * Generato automaticamente con JU2JMH (--ju-runner-benchmark) da
 * ReportClinicheServiceImplPrelevaDatiMappaTest.
 * Modifiche: aggiunta annotazioni JMH/AMBER (oscnn) e rimozione
 * dei metodi di test non target (mantenuto solo TC_PrelevaDatiMappa_5).
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@DynamicHalt(model = "oscnn")
@State(Scope.Thread)
public class ReportClinicheServiceImplPrelevaDatiMappaTest_JU5Benchmark {

    private final Launcher launcher = LauncherFactory.create();

    private void runBenchmark(String className, String methodName) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request().selectors(selectMethod(className, methodName)).build();
        this.launcher.execute(request);
    }

    @Benchmark
    public void benchmark_TC_PrelevaDatiMappa_5() {
        this.runBenchmark("it.safepet.backend.reportCliniche.service.ReportClinicheServiceImplPrelevaDatiMappaTest", "TC_PrelevaDatiMappa_5");
    }
}
