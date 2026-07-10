package attendance.ui;

import attendance.model.Analytics;
import attendance.service.AttendanceService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class AnalyticsPanel extends JPanel {
    private final AttendanceService attendanceService;
    
    private CardPanel cardOverall;
    private CardPanel cardHighest;
    private CardPanel cardLowest;
    private CardPanel cardAverage;

    private JPanel graphsGrid;

    public AnalyticsPanel(AttendanceService service) {
        this.attendanceService = service;
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initCards();
        initGraphsContainer();
        refresh();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Attendance Analytics & Insights");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Statistical summaries, subject-wise comparative charts, and monthly trends");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(170, 175, 195));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initCards() {
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setPreferredSize(new Dimension(0, 110));

        cardOverall = new CardPanel("Overall Attendance", "0.0%", "Average attendance logged", new Color(52, 73, 94, 180), Color.WHITE);
        cardHighest = new CardPanel("Highest Student Rate", "0.0%", "Individual peak record", new Color(46, 204, 113, 180), Color.WHITE);
        cardLowest = new CardPanel("Lowest Student Rate", "0.0%", "Individual lowest record", new Color(231, 76, 60, 180), Color.WHITE);
        cardAverage = new CardPanel("System Avg Rate", "0.0%", "System class benchmark", new Color(52, 152, 219, 180), Color.WHITE);

        cardsGrid.add(cardOverall);
        cardsGrid.add(cardHighest);
        cardsGrid.add(cardLowest);
        cardsGrid.add(cardAverage);

        add(cardsGrid, BorderLayout.CENTER);
    }

    private void initGraphsContainer() {
        graphsGrid = new JPanel(new GridLayout(1, 3, 15, 0));
        graphsGrid.setOpaque(false);
        graphsGrid.setPreferredSize(new Dimension(0, 320));
        add(graphsGrid, BorderLayout.SOUTH);
    }

    public final void refresh() {
        Analytics stats = attendanceService.getDashboardAnalytics();

        // Update statistical cards
        cardOverall.updateValue(String.format("%.1f%%", stats.getOverallPercentage()));
        cardHighest.updateValue(String.format("%.1f%%", stats.getHighestAttendance()));
        cardLowest.updateValue(String.format("%.1f%%", stats.getLowestAttendance()));
        cardAverage.updateValue(String.format("%.1f%%", stats.getAverageAttendance()));

        graphsGrid.removeAll();

        // 1. Pie Chart - Present vs Absent distribution
        DefaultPieDataset pieDataset = new DefaultPieDataset();
        // Since we want overall ratios, we can use average rate
        double overallPct = stats.getOverallPercentage();
        pieDataset.setValue("Present", overallPct);
        pieDataset.setValue("Absent", 100.0 - overallPct);

        JFreeChart pieChart = ChartFactory.createPieChart("Overall Attendance Ratio", pieDataset, true, true, false);
        stylePieChart(pieChart);
        ChartPanel piePanel = new ChartPanel(pieChart);
        graphsGrid.add(piePanel);

        // 2. Bar Chart - Subject Wise Attendance
        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
        Map<String, Double> subjectStats = stats.getSubjectWiseAttendance();
        if (subjectStats.isEmpty()) {
            barDataset.addValue(0, "Attendance", "No Data");
        } else {
            for (Map.Entry<String, Double> entry : subjectStats.entrySet()) {
                String sub = entry.getKey();
                // Truncate long subject names for display
                String label = sub.length() > 12 ? sub.substring(0, 10) + ".." : sub;
                barDataset.addValue(entry.getValue(), "Attendance %", label);
            }
        }

        JFreeChart barChart = ChartFactory.createBarChart(
            "Subject-wise Performance",
            "Subject", "Percentage (%)",
            barDataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );
        styleBarChart(barChart);
        ChartPanel barPanel = new ChartPanel(barChart);
        graphsGrid.add(barPanel);

        // 3. Line Chart - Monthly Trend
        DefaultCategoryDataset lineDataset = new DefaultCategoryDataset();
        Map<String, Double> monthlyStats = stats.getMonthlyAttendance();
        if (monthlyStats.isEmpty()) {
            lineDataset.addValue(0, "Rate", "No Data");
        } else {
            for (Map.Entry<String, Double> entry : monthlyStats.entrySet()) {
                lineDataset.addValue(entry.getValue(), "Rate", entry.getKey());
            }
        }

        JFreeChart lineChart = ChartFactory.createLineChart(
            "Monthly Attendance Trend",
            "Month", "Percentage (%)",
            lineDataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );
        styleLineChart(lineChart);
        ChartPanel linePanel = new ChartPanel(lineChart);
        graphsGrid.add(linePanel);

        graphsGrid.revalidate();
        graphsGrid.repaint();
    }

    private void stylePieChart(JFreeChart chart) {
        chart.setBackgroundPaint(new Color(255, 255, 255, 10));
        chart.getTitle().setPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 13));
        chart.getLegend().setBackgroundPaint(new Color(0, 0, 0, 0));
        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 10));
        chart.getLegend().setItemPaint(Color.LIGHT_GRAY);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(0, 0, 0, 0));
        plot.setOutlineVisible(false);
        plot.setSectionPaint("Present", new Color(46, 204, 113));
        plot.setSectionPaint("Absent", new Color(231, 76, 60));
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 9));
        plot.setLabelPaint(Color.LIGHT_GRAY);
        plot.setLabelBackgroundPaint(new Color(0, 0, 0, 60));
        plot.setSimpleLabels(true);
    }

    private void styleBarChart(JFreeChart chart) {
        chart.setBackgroundPaint(new Color(255, 255, 255, 10));
        chart.getTitle().setPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 13));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(0, 0, 0, 0));
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(new Color(255, 255, 255, 30));
        plot.getDomainAxis().setLabelPaint(Color.LIGHT_GRAY);
        plot.getDomainAxis().setTickLabelPaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setLabelPaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setTickLabelPaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setRange(0, 100);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(155, 89, 182)); // Purple
        renderer.setDrawBarOutline(false);
    }

    private void styleLineChart(JFreeChart chart) {
        chart.setBackgroundPaint(new Color(255, 255, 255, 10));
        chart.getTitle().setPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 13));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(0, 0, 0, 0));
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(new Color(255, 255, 255, 30));
        plot.getDomainAxis().setLabelPaint(Color.LIGHT_GRAY);
        plot.getDomainAxis().setTickLabelPaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setLabelPaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setTickLabelPaint(Color.LIGHT_GRAY);
        plot.getRangeAxis().setRange(0, 100);

        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(241, 196, 15)); // Gold / Yellow Line
        renderer.setSeriesShapesVisible(0, true);
        plot.setRenderer(renderer);
    }
}
