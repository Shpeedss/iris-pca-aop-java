package com.example.pcaaop;

import com.example.pcaaop.aspect.MetricsCollector;
import com.example.pcaaop.model.IrisRecord;
import com.example.pcaaop.pipeline.IrisPcaPipeline;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws Exception {
        IrisPcaPipeline pipeline = new IrisPcaPipeline();

        List<IrisRecord> dataset = pipeline.loadDataset("iris.csv");
        Map<String, Long> speciesCounts = dataset.stream()
                .collect(Collectors.groupingBy(IrisRecord::species, Collectors.counting()));
        System.out.println("Toplam Kayıt: " + dataset.size() + " | Tür Dağılımı: " + speciesCounts);

        double[][] scaled = pipeline.standardizeFeatures(dataset);
        double[][] pcaResult = pipeline.applyPca(scaled, 2);

        System.out.println("PCA Çıktı Boyutu: " + pcaResult.length + "x" + pcaResult[0].length);
        System.out.println("--- AOP Performans Metrikleri ---");
        for (MetricsCollector.MetricEntry entry : MetricsCollector.getEntries()) {
            System.out.printf("%s -> Süre: %.3f ms | Bellek: %d KB | Durum: %s%n",
                    entry.methodName(), entry.durationMs(), entry.usedMemoryKb(), entry.status());
        }
    }
}
