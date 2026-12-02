package com.example.pcaaop.pipeline;

import com.example.pcaaop.model.IrisRecord;
import org.ejml.simple.SimpleMatrix;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class IrisPcaPipeline {

    public List<IrisRecord> loadDataset(String resourcePath) throws Exception {
        List<IrisRecord> records = new ArrayList<>();
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalArgumentException("Kaynak bulunamadı: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                records.add(new IrisRecord(
                        Double.parseDouble(parts[0].trim()),
                        Double.parseDouble(parts[1].trim()),
                        Double.parseDouble(parts[2].trim()),
                        Double.parseDouble(parts[3].trim()),
                        parts[4].trim()
                ));
            }
        }
        return records;
    }

    public double[][] standardizeFeatures(List<IrisRecord> records) {
        int n = records.size();
        int d = 4;
        double[][] data = new double[n][d];
        double[] means = new double[d];
        double[] stds = new double[d];

        for (int i = 0; i < n; i++) {
            double[] f = records.get(i).features();
            for (int j = 0; j < d; j++) {
                data[i][j] = f[j];
                means[j] += f[j];
            }
        }
        for (int j = 0; j < d; j++) {
            means[j] /= n;
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < d; j++) {
                double diff = data[i][j] - means[j];
                stds[j] += diff * diff;
            }
        }
        for (int j = 0; j < d; j++) {
            stds[j] = Math.sqrt(stds[j] / (n - 1));
            if (stds[j] == 0.0) {
                stds[j] = 1.0;
            }
        }

        double[][] scaled = new double[n][d];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < d; j++) {
                scaled[i][j] = (data[i][j] - means[j]) / stds[j];
            }
        }
        return scaled;
    }

    public double[][] applyPca(double[][] standardizedData, int components) {
        SimpleMatrix x = new SimpleMatrix(standardizedData);
        int n = x.getNumRows();
        SimpleMatrix cov = x.transpose().mult(x).divide(n - 1);

        var evd = cov.eig();
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < evd.getNumberOfEigenvalues(); i++) {
            indices.add(i);
        }
        indices.sort((a, b) -> Double.compare(
                evd.getEigenvalue(b).getReal(),
                evd.getEigenvalue(a).getReal()
        ));

        int cols = x.getNumCols();
        SimpleMatrix projection = new SimpleMatrix(cols, components);
        for (int c = 0; c < components; c++) {
            SimpleMatrix vec = evd.getEigenVector(indices.get(c));
            for (int r = 0; r < cols; r++) {
                projection.set(r, c, vec.get(r, 0));
            }
        }

        SimpleMatrix projected = x.mult(projection);
        double[][] result = new double[n][components];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < components; j++) {
                result[i][j] = projected.get(i, j);
            }
        }
        return result;
    }
}
