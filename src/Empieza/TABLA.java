package Empieza;

import java.awt.EventQueue;
import java.awt.Font;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import weka.classifiers.Classifier;
import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

public class TABLA extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textField;
    private JTextField textField_1;
    private JTextField textField_2;
    private JTextField textField_3;
    private JTextField textField_4;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Conexión a BD
    private String url = "jdbc:postgresql://localhost:5432/TITANS PELICULAS";
    private String user = "postgres";
    private String password = "2142";
 
    private ArrayList<String> directoresUnicos = new ArrayList<>();

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    TABLA frame = new TABLA();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public TABLA() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 641, 385);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);
        
        inicializarComponentes();
        cargarDatosBD();
        cargarDirectoresUnicos();
    }
    
    private void inicializarComponentes() {
        textField = new JTextField();
        textField.setBounds(461, 85, 96, 18);
        contentPane.add(textField);
        textField.setColumns(10);
        
        textField_1 = new JTextField();
        textField_1.setBounds(461, 116, 96, 18);
        contentPane.add(textField_1);
        textField_1.setColumns(10);
        
        textField_2 = new JTextField();
        textField_2.setBounds(461, 144, 96, 18);
        contentPane.add(textField_2);
        textField_2.setColumns(10);
        
        textField_3 = new JTextField();
        textField_3.setBounds(461, 172, 96, 18);
        contentPane.add(textField_3);
        textField_3.setColumns(10);
        
        textField_4 = new JTextField();
        textField_4.setBounds(461, 200, 96, 18);
        contentPane.add(textField_4);
        textField_4.setColumns(10);
        
        JLabel lblNewLabel = new JLabel("TITULO");
        lblNewLabel.setBounds(326, 88, 52, 12);
        contentPane.add(lblNewLabel);
        
        JLabel lblNewLabel_1 = new JLabel("DIRECTOR");
        lblNewLabel_1.setBounds(326, 119, 74, 12);
        contentPane.add(lblNewLabel_1);
        
        JLabel lblNewLabel_2 = new JLabel("FECHA-ESTRENO");
        lblNewLabel_2.setBounds(326, 147, 87, 12);
        contentPane.add(lblNewLabel_2);
        
        JLabel lblNewLabel_3 = new JLabel("RECAUDACION-MUNDIAL");
        lblNewLabel_3.setBounds(326, 175, 125, 12);
        contentPane.add(lblNewLabel_3);
        
        JLabel lblNewLabel_4 = new JLabel("METASCORE");
        lblNewLabel_4.setBounds(326, 203, 105, 12);
        contentPane.add(lblNewLabel_4);
        
        JLabel lblNewLabel_6 = new JLabel("LISTADO DE PELICULAS ");
        lblNewLabel_6.setFont(new Font("Arial Black", Font.PLAIN, 15));
        lblNewLabel_6.setBounds(213, 10, 218, 37);
        contentPane.add(lblNewLabel_6);
        
        JPanel panel = new JPanel();
        panel.setBounds(44, 79, 218, 164);
        contentPane.add(panel);
        panel.setLayout(null);
        
        tableModel = new DefaultTableModel(new String[]{"Título", "Director", "Fecha", "Recaudación", "Metascore"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(10, 10, 198, 144);
        panel.add(scrollPane);
        
        JButton btnNewButton = new JButton("ELIMINAR");
        btnNewButton.setBounds(263, 275, 84, 20);
        contentPane.add(btnNewButton);
        
        JButton btnNewButton_1 = new JButton("PREDECIR MEJOR");
        btnNewButton_1.setBounds(370, 275, 110, 20);
        contentPane.add(btnNewButton_1);
        
        JButton btnNewButton_2 = new JButton("MENOS POPULAR");
        btnNewButton_2.setBounds(490, 275, 117, 20);
        contentPane.add(btnNewButton_2);
        
        JButton btnNewButton_3 = new JButton("GUARDAR");
        btnNewButton_3.setBounds(152, 275, 84, 20);
        contentPane.add(btnNewButton_3);
        
        JButton btnNewButton_4 = new JButton("AGREGAR");
        btnNewButton_4.setBounds(44, 275, 84, 20);
        contentPane.add(btnNewButton_4);
        
        btnNewButton_4.addActionListener(e -> agregarPelicula());
        btnNewButton_3.addActionListener(e -> guardarPelicula());
        btnNewButton.addActionListener(e -> eliminarPelicula());
        btnNewButton_1.addActionListener(e -> predecirMejorPelicula());
        btnNewButton_2.addActionListener(e -> mostrarMenosPopular());
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                cargarDatosFormulario();
            }
        });
    }
    
    private void cargarDatosBD() {
        try (Connection cn = DriverManager.getConnection(url, user, password)) {
            String consulta = "SELECT titulo, director, fecha_estreno, recaudacion_mundial, metascore FROM peliculas_2025";
            PreparedStatement ps = cn.prepareStatement(consulta);
            ResultSet rs = ps.executeQuery();
            
            tableModel.setRowCount(0); // Limpiar tabla
            
            while (rs.next()) {
                String titulo = rs.getString("titulo");
                String director = rs.getString("director");
                Date fecha = rs.getDate("fecha_estreno");
                double recaudacion = rs.getDouble("recaudacion_mundial");
                int metascore = rs.getInt("metascore");
                
                tableModel.addRow(new Object[]{titulo, director, fecha, recaudacion, metascore});
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
        }
    }
    
    private void cargarDirectoresUnicos() {
        try (Connection cn = DriverManager.getConnection(url, user, password)) {
            String consulta = "SELECT DISTINCT director FROM peliculas_2025";
            PreparedStatement ps = cn.prepareStatement(consulta);
            ResultSet rs = ps.executeQuery();
            
            directoresUnicos.clear();
            while (rs.next()) {
                directoresUnicos.add(rs.getString("director"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("Error al cargar directores: " + e.getMessage());
        }
    }
    
    private void agregarPelicula() {
        textField.setText("");
        textField_1.setText("");
        textField_2.setText("");
        textField_3.setText("");
        textField_4.setText("");
    }
    
    private void guardarPelicula() {
        if (validarCampos()) {
            try (Connection cn = DriverManager.getConnection(url, user, password)) {
                String consulta = "INSERT INTO peliculas_2025 (titulo, director, fecha_estreno, recaudacion_mundial, metascore) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = cn.prepareStatement(consulta);
                
                ps.setString(1, textField.getText());
                ps.setString(2, textField_1.getText());
                ps.setDate(3, Date.valueOf(textField_2.getText()));
                ps.setDouble(4, Double.parseDouble(textField_3.getText()));
                ps.setInt(5, Integer.parseInt(textField_4.getText()));
                
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    JOptionPane.showMessageDialog(this, "Película guardada exitosamente");
                    cargarDatosBD();
                    cargarDirectoresUnicos();
                }
                
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Use YYYY-MM-DD");
            }
        }
    }
    
    private void eliminarPelicula() {
        int filaSeleccionada = table.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una película para eliminar");
            return;
        }
        
        String titulo = table.getValueAt(filaSeleccionada, 0).toString();
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de eliminar la película: " + titulo + "?", 
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try (Connection cn = DriverManager.getConnection(url, user, password)) {
                String consulta = "DELETE FROM peliculas_2025 WHERE titulo = ?";
                PreparedStatement ps = cn.prepareStatement(consulta);
                ps.setString(1, titulo);
                
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    JOptionPane.showMessageDialog(this, "Película eliminada exitosamente");
                    cargarDatosBD();
                    cargarDirectoresUnicos();
                }
                
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage());
            }
        }
    }
    
    private void predecirMejorPelicula() {
        try {
            Instances dataset = crearDatasetML();
            if (dataset.numInstances() == 0) {
                JOptionPane.showMessageDialog(this, "No hay datos suficientes para entrenar el modelo");
                return;
            }
            
            Classifier model = new J48();
            model.buildClassifier(dataset);
            
            String mejorPelicula = "";
            String mejorDirector = "";
            double mejorRecaudacion = 0;
            String mejorMes = "";
            double maximaProbabilidad = 0;
            int peliculaIndex = -1;
            
            // Array para almacenar probabilidades de cada película
            ArrayList<Double> probabilidades = new ArrayList<>();
            
            for (int i = 0; i < dataset.numInstances(); i++) {
                Instance instancia = dataset.instance(i);
                double[] distribucion = model.distributionForInstance(instancia);
                double probExcelente = distribucion[0]; // índice 0 = "excelente"
                
                probabilidades.add(probExcelente);
                
                if (probExcelente > maximaProbabilidad) {
                    maximaProbabilidad = probExcelente;
                    peliculaIndex = i;
                    
                    mejorPelicula = getTituloPorIndice(i);
                    mejorDirector = instancia.stringValue(0);
                    mejorRecaudacion = instancia.value(1);
                    mejorMes = instancia.stringValue(2);
                }
            }
            
            if (peliculaIndex != -1) {
                StringBuilder resultado = new StringBuilder();
                resultado.append("🏆 MEJOR PELÍCULA PREDICHA 🏆\n\n");
                resultado.append("Título: ").append(mejorPelicula).append("\n");
                resultado.append("Director: ").append(mejorDirector).append("\n");
                resultado.append("Recaudación: $").append(mejorRecaudacion).append("M\n");
                resultado.append("Mes de estreno: ").append(mejorMes).append("\n");
                resultado.append("Probabilidad de ser EXCELENTE: ").append(String.format("%.2f%%", maximaProbabilidad * 100)).append("\n\n");
                
                resultado.append("TOP 3 PELÍCULAS PREDICHAS:\n");
                ArrayList<Integer> topIndices = getTopNIndices(probabilidades, 3);
                for (int j = 0; j < topIndices.size(); j++) {
                    int idx = topIndices.get(j);
                    String titulo = getTituloPorIndice(idx);
                    double prob = probabilidades.get(idx);
                    resultado.append((j + 1)).append(". ").append(titulo)
                            .append(" - ").append(String.format("%.2f%%", prob * 100)).append("\n");
                }
                
                JOptionPane.showMessageDialog(this, resultado.toString(), 
                    "PREDICCIÓN DE MEJOR PELÍCULA", JOptionPane.INFORMATION_MESSAGE);
                
                resaltarMejorPeliculaEnTabla(mejorPelicula);
                
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo determinar la mejor película");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en predicción: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private ArrayList<Integer> getTopNIndices(ArrayList<Double> valores, int n) {
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < valores.size(); i++) {
            indices.add(i);
        }
        
        indices.sort((i1, i2) -> Double.compare(valores.get(i2), valores.get(i1)));
        
        return new ArrayList<>(indices.subList(0, Math.min(n, indices.size())));
    }
    
    private String getTituloPorIndice(int index) {
        try (Connection cn = DriverManager.getConnection(url, user, password)) {
            String consulta = "SELECT titulo FROM peliculas_2025 ORDER BY titulo LIMIT 1 OFFSET ?";
            PreparedStatement ps = cn.prepareStatement(consulta);
            ps.setInt(1, index);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getString("titulo");
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("Error al obtener título: " + e.getMessage());
        }
        
        return "Película " + (index + 1);
    }
    
    private void resaltarMejorPeliculaEnTabla(String tituloMejor) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 0).equals(tituloMejor)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                break;
            }
        }
    }
    
    private void mostrarMenosPopular() {
        try (Connection cn = DriverManager.getConnection(url, user, password)) {
            String consulta = "SELECT titulo, metascore FROM peliculas_2025 ORDER BY metascore ASC LIMIT 1";
            PreparedStatement ps = cn.prepareStatement(consulta);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String titulo = rs.getString("titulo");
                int metascore = rs.getInt("metascore");
                
                JOptionPane.showMessageDialog(this, 
                    "PELÍCULA MENOS POPULAR:\n" +
                    "Título: " + titulo + "\n" +
                    "Metascore: " + metascore + "\n" +
                    "Clasificación: " + clasificarMetascore(metascore));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage());
        }
    }
    
    private Instances crearDatasetML() {
        try (Connection cn = DriverManager.getConnection(url, user, password)) {
            String consulta = "SELECT titulo, director, recaudacion_mundial, fecha_estreno, metascore FROM peliculas_2025";
            PreparedStatement ps = cn.prepareStatement(consulta);
            ResultSet rs = ps.executeQuery();
            
            ArrayList<Attribute> atributos = new ArrayList<>();
            
            ArrayList<String> valoresDirectores = new ArrayList<>(directoresUnicos);
            valoresDirectores.add("Otro");
            atributos.add(new Attribute("director", valoresDirectores));
            
            atributos.add(new Attribute("recaudacion_mundial"));
            
            ArrayList<String> valoresMeses = new ArrayList<>();
            String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                             "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
            for (String mes : meses) valoresMeses.add(mes);
            atributos.add(new Attribute("mes_estreno", valoresMeses));
            
            ArrayList<String> valoresCritica = new ArrayList<>();
            valoresCritica.add("excelente");
            valoresCritica.add("buena");
            valoresCritica.add("regular");
            valoresCritica.add("mala");
            atributos.add(new Attribute("critica", valoresCritica));
            
            Instances data = new Instances("dataset_peliculas", atributos, 0);
            data.setClassIndex(data.numAttributes() - 1);
            
            while (rs.next()) {
                Instance instance = new DenseInstance(data.numAttributes());
                
                String director = rs.getString("director");
                if (!valoresDirectores.contains(director)) director = "Otro";
                instance.setValue(atributos.get(0), director);
                
                instance.setValue(atributos.get(1), rs.getDouble("recaudacion_mundial"));
                
                Date fecha = rs.getDate("fecha_estreno");
                int mes = fecha.toLocalDate().getMonthValue() - 1;
                instance.setValue(atributos.get(2), valoresMeses.get(mes));
                
                int metascore = rs.getInt("metascore");
                instance.setValue(atributos.get(3), clasificarMetascore(metascore));
                
                instance.setDataset(data);
                data.add(instance);
            }
            
            rs.close();
            ps.close();
            return data;
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al crear dataset: " + e.getMessage());
            return new Instances("vacio", new ArrayList<Attribute>(), 0);
        }
    }
    
    private String clasificarMetascore(int metascore) {
        if (metascore >= 80) return "excelente";
        else if (metascore >= 60) return "buena";
        else if (metascore >= 40) return "regular";
        else return "mala";
    }
    
    private void cargarDatosFormulario() {
        int fila = table.getSelectedRow();
        if (fila != -1) {
            textField.setText(table.getValueAt(fila, 0).toString());
            textField_1.setText(table.getValueAt(fila, 1).toString());
            textField_2.setText(table.getValueAt(fila, 2).toString());
            textField_3.setText(table.getValueAt(fila, 3).toString());
            textField_4.setText(table.getValueAt(fila, 4).toString());
        }
    }
    
    private boolean validarCampos() {
        if (textField.getText().trim().isEmpty() ||
            textField_1.getText().trim().isEmpty() ||
            textField_2.getText().trim().isEmpty() ||
            textField_3.getText().trim().isEmpty() ||
            textField_4.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios");
            return false;
        }
        
        try {
            Double.parseDouble(textField_3.getText());
            Integer.parseInt(textField_4.getText());
            Date.valueOf(textField_2.getText()); 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Formato incorrecto en Recaudación, Metascore o Fecha");
            return false;
        }
        
        return true;
    }
}