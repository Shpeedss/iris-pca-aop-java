package com.example.pcaaop.aspect;

import com.example.pcaaop.model.IrisRecord;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import java.util.List;
import java.util.logging.Logger;

@Aspect
public class PcaMonitoringAspect {

    private static final Logger LOGGER = Logger.getLogger(PcaMonitoringAspect.class.getName());

    @Pointcut("execution(* com.example.pcaaop.pipeline.IrisPcaPipeline.*(..))")
    public void pipelineMethods() {}

    @Around("pipelineMethods()")
    public Object monitorExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        LOGGER.info("[START] Metod çağrısı: " + methodName);
        validateInputs(methodName, args);

        Runtime runtime = Runtime.getRuntime();
        long beforeMem = runtime.totalMemory() - runtime.freeMemory();
        long startNs = System.nanoTime();

        String status = "SUCCESS";
        try {
            Object result = joinPoint.proceed();
            validateOutput(methodName, result);
            return result;
        } catch (Throwable ex) {
            status = "FAILED";
            LOGGER.severe("[ERROR] " + methodName + " sırasında hata: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
            throw ex;
        } finally {
            long elapsedNs = System.nanoTime() - startNs;
            double durationMs = elapsedNs / 1_000_000.0;
            long afterMem = runtime.totalMemory() - runtime.freeMemory();
            long usedKb = Math.max(0L, (afterMem - beforeMem) / 1024L);

            MetricsCollector.record(methodName, durationMs, usedKb, status);
            LOGGER.info(String.format(
                    "[END] %s | Durum: %s | Süre: %.3f ms | Bellek Farkı: %d KB",
                    methodName, status, durationMs, usedKb
            ));
        }
    }

    private void validateInputs(String methodName, Object[] args) {
        if ("standardizeFeatures".equals(methodName) && args.length > 0 && args[0] instanceof List<?>) {
            List<?> list = (List<?>) args[0];
            if (list.isEmpty()) {
                throw new IllegalArgumentException("Doğrulama hatası: Iris kayıt listesi boş.");
            }
            for (Object item : list) {
                if (item instanceof IrisRecord) {
                    IrisRecord rec = (IrisRecord) item;
                    for (double v : rec.features()) {
                        if (Double.isNaN(v) || Double.isInfinite(v)) {
                            throw new IllegalArgumentException("Doğrulama hatası: Geçersiz özellik değeri tespit edildi.");
                        }
                    }
                }
            }
        } else if ("applyPca".equals(methodName) && args.length >= 2) {
            if (!(args[0] instanceof double[][]) || ((double[][]) args[0]).length == 0) {
                throw new IllegalArgumentException("Doğrulama hatası: PCA için geçerli matris gerekli.");
            }
            double[][] matrix = (double[][]) args[0];
            int k = (Integer) args[1];
            if (k < 1 || k > matrix[0].length) {
                throw new IllegalArgumentException("Doğrulama hatası: Bileşen sayısı geçersiz: " + k);
            }
        }
    }

    private void validateOutput(String methodName, Object result) {
        if ("loadDataset".equals(methodName) && result instanceof List<?> && ((List<?>) result).isEmpty()) {
            throw new IllegalStateException("Doğrulama hatası: Yüklenen veri seti boş.");
        }
        if (result instanceof double[][]) {
            double[][] matrix = (double[][]) result;
            for (double[] row : matrix) {
                for (double val : row) {
                    if (Double.isNaN(val) || Double.isInfinite(val)) {
                        throw new IllegalStateException("Doğrulama hatası: Çıktı matrisinde NaN/Infinity bulundu.");
                    }
                }
            }
        }
    }
}