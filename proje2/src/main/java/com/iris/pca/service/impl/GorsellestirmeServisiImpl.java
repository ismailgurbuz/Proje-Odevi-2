package com.iris.pca.service.impl;

import com.iris.pca.annotation.Logla;
import com.iris.pca.annotation.PerformansIzle;
import com.iris.pca.annotation.ZamanOlc;
import com.iris.pca.exception.PcaHesaplamaHatasi;
import com.iris.pca.model.MetodPerformansMetrigi;
import com.iris.pca.model.PcaSonucu;
import com.iris.pca.service.GorsellestirmeServisi;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.DatasetRenderingOrder;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Polygon;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * JFreeChart kullanarak PCA Scatter Plot, Scree Plot ve AOP Performans Grafiği üreten servis.
 */
@Service
public class GorsellestirmeServisiImpl implements GorsellestirmeServisi {

    private static final Logger log = LoggerFactory.getLogger(GorsellestirmeServisiImpl.class);
    private static final int GENISLIK = 1200;
    private static final int YUKSEKLIK = 800;

    @Override
    @Logla(aciklama = "PC1-PC2 dağılım grafiğinin (Scatter Plot) PNG olarak üretilmesi")
    @ZamanOlc(esikMs = 1500)
    @PerformansIzle
    public void pcaDagilimGrafigiOlustur(PcaSonucu sonuc, String dosyaYolu) {
        JFreeChart chart = scatterChartOlustur(sonuc);
        pngKaydet(chart, dosyaYolu);
    }

    @Override
    @Logla(aciklama = "Açıklanan varyans Scree Plot grafiğinin PNG olarak üretilmesi")
    @ZamanOlc(esikMs = 1500)
    @PerformansIzle
    public void screePlotOlustur(PcaSonucu sonuc, String dosyaYolu) {
        JFreeChart chart = screeChartOlustur(sonuc);
        pngKaydet(chart, dosyaYolu);
    }

    @Override
    @Logla(aciklama = "AOP metod performans metrikleri grafiğinin PNG olarak üretilmesi")
    @ZamanOlc(esikMs = 1500)
    @PerformansIzle
    public void performansGrafigiOlustur(List<MetodPerformansMetrigi> metrikler, String dosyaYolu) {
        JFreeChart chart = performansChartOlustur(metrikler);
        pngKaydet(chart, dosyaYolu);
    }

    @Override
    @Logla(aciklama = "Grafiklerin Swing penceresinde görüntülenmesi")
    @ZamanOlc(esikMs = 2000)
    @PerformansIzle
    public void grafikleriPenceredeGoster(PcaSonucu sonuc, List<MetodPerformansMetrigi> metrikler) {
        if (GraphicsEnvironment.isHeadless()) {
            log.info("Headless ortam algılandı; Swing penceresi açılmadı, PNG grafikleri oluşturuldu.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Iris Veri Seti - PCA ve AOP Analiz Görselleştirmesi");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JTabbedPane sekmeler = new JTabbedPane();
            sekmeler.addTab("PCA Dağılımı (PC1 vs PC2)", new ChartPanel(scatterChartOlustur(sonuc)));
            sekmeler.addTab("Scree Plot (Varyans Oranları)", new ChartPanel(screeChartOlustur(sonuc)));
            sekmeler.addTab("AOP Performans Metrikleri", new ChartPanel(performansChartOlustur(metrikler)));

            frame.setContentPane(sekmeler);
            frame.setSize(1024, 720);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private JFreeChart scatterChartOlustur(PcaSonucu sonuc) {
        Map<String, XYSeries> seriler = new LinkedHashMap<>();
        double[][] veri = sonuc.getDonusturulmusVeri();
        List<String> turler = sonuc.getTurler();

        for (int i = 0; i < veri.length; i++) {
            String tur = turler.get(i);
            XYSeries seri = seriler.computeIfAbsent(tur, XYSeries::new);
            double pc1 = veri[i][0];
            double pc2 = veri[i].length > 1 ? veri[i][1] : 0.0;
            seri.add(pc1, pc2);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        for (XYSeries seri : seriler.values()) {
            dataset.addSeries(seri);
        }

        double[] oranlar = sonuc.getAciklananVaryansOranlari();
        String xEtiket = String.format(Locale.US, "PC1 (Açıklanan Varyans: %%%.2f)", oranlar[0] * 100.0);
        String yEtiket = String.format(Locale.US, "PC2 (Açıklanan Varyans: %%%.2f)",
                oranlar.length > 1 ? oranlar[1] * 100.0 : 0.0);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Iris Veri Seti - Temel Bileşenler Analizi (PCA) 2B Dağılım Grafiği",
                xEtiket,
                yEtiket,
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 18));

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(new Color(248, 250, 252));
        plot.setDomainGridlinePaint(new Color(203, 213, 225));
        plot.setRangeGridlinePaint(new Color(203, 213, 225));
        plot.setDomainZeroBaselineVisible(true);
        plot.setRangeZeroBaselineVisible(true);
        plot.setDomainZeroBaselinePaint(new Color(148, 163, 184));
        plot.setRangeZeroBaselinePaint(new Color(148, 163, 184));

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);
        Color[] renkler = {
                new Color(37, 99, 235),   // Iris-setosa: Mavi
                new Color(217, 119, 6),   // Iris-versicolor: Turuncu
                new Color(16, 185, 129)   // Iris-virginica: Zümrüt Yeşili
        };

        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            renderer.setSeriesPaint(i, renkler[i % renkler.length]);
            if (i % 3 == 0) {
                renderer.setSeriesShape(i, new Ellipse2D.Double(-5, -5, 10, 10));
            } else if (i % 3 == 1) {
                renderer.setSeriesShape(i, new Rectangle2D.Double(-5, -5, 10, 10));
            } else {
                Polygon ucgen = new Polygon(new int[]{0, 6, -6}, new int[]{-6, 5, 5}, 3);
                renderer.setSeriesShape(i, ucgen);
            }
        }
        plot.setRenderer(renderer);
        return chart;
    }

    private JFreeChart screeChartOlustur(PcaSonucu sonuc) {
        DefaultCategoryDataset bireyselDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset kumulatifDataset = new DefaultCategoryDataset();

        double[] oranlar = sonuc.getAciklananVaryansOranlari();
        double[] kumulatif = sonuc.getKumulatifVaryansOranlari();
        double[] ozdegerler = sonuc.getOzdegerler();

        for (int i = 0; i < oranlar.length; i++) {
            String kategori = String.format(Locale.US, "PC%d (λ=%.3f)", i + 1, ozdegerler[i]);
            bireyselDataset.addValue(oranlar[i] * 100.0, "Bireysel Varyans (%)", kategori);
            kumulatifDataset.addValue(kumulatif[i] * 100.0, "Kümülatif Varyans (%)", kategori);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "PCA Scree Plot - Temel Bileşenlerin Açıkladığı Varyans Oranları",
                "Temel Bileşenler ve Özdeğerler",
                "Açıklanan Varyans (%)",
                bireyselDataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 18));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(248, 250, 252));
        plot.setRangeGridlinePaint(new Color(203, 213, 225));
        plot.setDataset(1, kumulatifDataset);
        plot.setDatasetRenderingOrder(DatasetRenderingOrder.FORWARD);

        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setRange(0.0, 110.0);

        DecimalFormat df = new DecimalFormat("0.00'%'", DecimalFormatSymbols.getInstance(Locale.US));

        BarRenderer barRenderer = (BarRenderer) plot.getRenderer(0);
        barRenderer.setBarPainter(new StandardBarPainter());
        barRenderer.setSeriesPaint(0, new Color(59, 130, 246));
        barRenderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", df));
        barRenderer.setDefaultItemLabelsVisible(true);
        barRenderer.setDefaultPositiveItemLabelPosition(
                new ItemLabelPosition(ItemLabelAnchor.OUTSIDE12, TextAnchor.BOTTOM_CENTER));

        LineAndShapeRenderer lineRenderer = new LineAndShapeRenderer(true, true);
        lineRenderer.setSeriesPaint(0, new Color(220, 38, 38));
        lineRenderer.setSeriesStroke(0, new BasicStroke(3.0f));
        lineRenderer.setSeriesShape(0, new Ellipse2D.Double(-5, -5, 10, 10));
        lineRenderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("Küm: {2}", df));
        lineRenderer.setDefaultItemLabelsVisible(true);
        lineRenderer.setItemLabelAnchorOffset(14.0);
        lineRenderer.setDefaultPositiveItemLabelPosition(
                new ItemLabelPosition(ItemLabelAnchor.OUTSIDE2, TextAnchor.BOTTOM_LEFT));
        plot.setRenderer(1, lineRenderer);

        return chart;
    }

    private JFreeChart performansChartOlustur(List<MetodPerformansMetrigi> metrikler) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (MetodPerformansMetrigi m : metrikler) {
            dataset.addValue(m.getToplamSureMs(), "Toplam Süre (ms)", m.getMetodAdi());
            dataset.addValue(m.getOrtalamaSureMs(), "Ortalama Süre (ms)", m.getMetodAdi());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "AOP Performans Analizi - Servis Metodları Çalışma Süreleri",
                "Servis Metodu",
                "Süre (ms)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 18));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(248, 250, 252));
        plot.setRangeGridlinePaint(new Color(203, 213, 225));

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, new Color(37, 99, 235));
        renderer.setSeriesPaint(1, new Color(16, 185, 129));
        DecimalFormat df = new DecimalFormat("0.000", DecimalFormatSymbols.getInstance(Locale.US));
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", df));
        renderer.setDefaultItemLabelsVisible(true);

        return chart;
    }

    private void pngKaydet(JFreeChart chart, String dosyaYolu) {
        try {
            Path path = Path.of(dosyaYolu);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            ChartUtils.saveChartAsPNG(new File(dosyaYolu), chart, GENISLIK, YUKSEKLIK);
        } catch (IOException e) {
            throw new PcaHesaplamaHatasi("Grafik PNG dosyası kaydedilemedi: " + dosyaYolu, e);
        }
    }
}
