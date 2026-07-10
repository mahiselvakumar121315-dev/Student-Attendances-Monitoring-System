package attendance.ui;

import attendance.model.Analytics;
import attendance.service.AttendanceService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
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
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardPanel extends JPanel {
    private final AttendanceService attendanceService;
    private CardPanel cardTotal;
    private CardPanel cardPresent;
    private CardPanel cardAbsent;
    private CardPanel cardPercentage;
    
    private JPanel chartPanelContainer;

    public DashboardPanel(AttendanceService service) {
        this.attendanceService = service;
        setLayout(new BorderLayout(0, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        initHeader();
        initCards();
        initCharts();
        refresh();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel("System Dashboard");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblSubtitle = new JLabel("Overview of daily student attendance and performance analytics");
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

        cardTotal = new CardPanel("Total Students", "0", "Registered in system", new Color(44, 62, 80, 180), Color.WHITE);
        cardPresent = new CardPanel("Present Today", "0", "Attendance logged", new Color(39, 174, 96, 180), Color.WHITE);
        cardAbsent = new CardPanel("Absent Today", "0", "Attendance logged", new Color(192, 57, 43, 180), Color.WHITE);
        cardPercentage = new CardPanel("Attendance Rate", "0.0%", "Overall average", new Color(142, 68, 173, 180), Color.WHITE);

        cardsGrid.add(cardTotal);
        cardsGrid.add(cardPresent);
        cardsGrid.add(cardAbsent);
        cardsGrid.add(cardPercentage);

        add(cardsGrid, BorderLayout.CENTER);
    }

    private void initCharts() {
        chartPanelContainer = new JPanel(new GridLayout(1, 2, 20, 0));
        chartPanelContainer.setOpaque(false);
        chartPanelContainer.setPreferredSize(new Dimension(0, 320));
        add(chartPanelContainer, BorderLayout.SOUTH);
    }

    public final void refresh() {
        Analytics stats = attendanceService.getDashboardAnalytics();

        // Update cards
        cardTotal.updateValue(String.valueOf(stats.getTotalStudents()));
        cardPresent.updateValue(String.valueOf(stats.getPresentToday()));
        cardAbsent.updateValue(String.valueOf(stats.getAbsentToday()));
        cardPercentage.updateValue(String.format("%.1f%%", stats.getOverallPercentage()));
        
        // Re-generate charts
        chartPanelContainer.removeAll();
        
        // 1. Pie Chart - Present vs Absent Today
        DefaultPieDataset pieDataset = new DefaultPieDataset();
        pieDataset.setValue("Present", stats.getPresentToday());
        pieDataset.setValue("Absent", stats.getAbsentToday());
        
        JFreeChart pieChart = ChartFactory.createPieChart(
            "Today's Attendance Ratio", 
            pieDataset, 
            true, true, false
        );
        stylePieChart(pieChart);
        ChartPanel piePanel = new ChartPanel(pieChart);
        piePanel.setPreferredSize(new Dimension(0, 280));
        piePanel.setOpaque(false);
        chartPanelContainer.add(piePanel);

        // 2. Bar Chart - Department Wise Attendance
        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
        Map<String, Double> deptStats = stats.getDepartmentWiseAttendance();
        if (deptStats.isEmpty()) {
            barDataset.addValue(0, "Attendance %", "No Data");
        } else {
            for (Map.Entry<String, Double> entry : deptStats.entrySet()) {
                String deptAbbr = abbreviateDept(entry.getKey());
                barDataset.addValue(entry.getValue(), "Attendance %", deptAbbr);
            }
        }

        JFreeChart barChart = ChartFactory.createBarChart(
            "Department-wise Average Attendance",
            "Department", "Percentage (%)",
            barDataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );
        styleBarChart(barChart);
        ChartPanel barPanel = new ChartPanel(barChart);
        barPanel.setPreferredSize(new Dimension(0, 280));
        barPanel.setOpaque(false);
        chartPanelContainer.add(barPanel);

        chartPanelContainer.revalidate();
        chartPanelContainer.repaint();
    }

    private void stylePieChart(JFreeChart chart) {
        chart.setBackgroundPaint(new Color(255, 255, 255, 10)); // Glassy translucent background
        chart.getTitle().setPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        chart.getLegend().setBackgroundPaint(new Color(0, 0, 0, 0));
        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 11));
        chart.getLegend().setItemPaint(Color.LIGHT_GRAY);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(0, 0, 0, 0));
        plot.setOutlineVisible(false);
        plot.setSectionPaint("Present", new Color(46, 204, 113));
        plot.setSectionPaint("Absent", new Color(231, 76, 60));
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 10));
        plot.setLabelPaint(Color.LIGHT_GRAY);
        plot.setLabelBackgroundPaint(new Color(0, 0, 0, 80));
        plot.setSimpleLabels(true);
    }

    private void styleBarChart(JFreeChart chart) {
        chart.setBackgroundPaint(new Color(255, 255, 255, 10));
        chart.getTitle().setPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));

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
        renderer.setSeriesPaint(0, new Color(52, 152, 219)); // Premium Light Blue
        renderer.setDrawBarOutline(false);
        renderer.setItemMargin(0.1);
    }

    private String abbreviateDept(String fullDeptName) {
        if (fullDeptName.contains("Computer Science")) return "CSE";
        if (fullDeptName.contains("Information Technology")) return "IT";
        if (fullDeptName.contains("Electronics")) return "ECE";
        return fullDeptName.length() > 5 ? fullDeptName.substring(0, 4) + "." : fullDeptName;
    }
}
