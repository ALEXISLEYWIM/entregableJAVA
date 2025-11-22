package Empieza;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import weka.classifiers.Classifier;
import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances; 

public class TRABAJO1 {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/TITANS PELICULAS";
        String user = "postgres"; // usuario por defecto de PostgreSQL
        String password = "2142"; // cambia por tu password
        
        try {
            // 1. Conexión a la DB y ejecución de la QUERY
            Connection cn = DriverManager.getConnection(url, user, password);
            String consulta = "SELECT titulo, director, fecha_estreno, recaudacion_mundial, metascore FROM peliculas_2025";
            PreparedStatement ps = cn.prepareStatement(consulta);
            ResultSet rs = ps.executeQuery();

            // 2. CONSTRUCCIÓN DEL ESQUELETO DEL DATASET

            // 2.1 Definición de atributos
            ArrayList<Attribute> atributos = new ArrayList<Attribute>();
            
            ArrayList<String> valoresDirectores = new ArrayList<String>();
            valoresDirectores.add("Christopher Nolan");
            valoresDirectores.add("James Cameron");
            valoresDirectores.add("Steven Spielberg");
            valoresDirectores.add("Otro");
            atributos.add(new Attribute("director", valoresDirectores));
            
            atributos.add(new Attribute("recaudacion_mundial"));
            
            ArrayList<String> valoresMeses = new ArrayList<String>();
            valoresMeses.add("Enero"); valoresMeses.add("Febrero"); valoresMeses.add("Marzo");
            valoresMeses.add("Abril"); valoresMeses.add("Mayo"); valoresMeses.add("Junio");
            valoresMeses.add("Julio"); valoresMeses.add("Agosto"); valoresMeses.add("Septiembre");
            valoresMeses.add("Octubre"); valoresMeses.add("Noviembre"); valoresMeses.add("Diciembre");
            atributos.add(new Attribute("mes_estreno", valoresMeses));
            
            ArrayList<String> valoresCritica = new ArrayList<String>();
            valoresCritica.add("excelente");    
            valoresCritica.add("buena");       
            valoresCritica.add("regular");     
            valoresCritica.add("mala");         
            atributos.add(new Attribute("critica", valoresCritica));

            /
            Instances data = new Instances("dataset_peliculas", atributos, 0);
            
            data.setClassIndex(data.numAttributes() - 1);

            System.out.println("=== CARGANDO DATOS DE PELÍCULAS ===");
            while (rs.next()) {
                Instance instance = new DenseInstance(data.numAttributes());
                
                
                String director = rs.getString("director");
                if (!valoresDirectores.contains(director)) {
                    director = "Otro";
                }
                instance.setValue(atributos.get(0), director);
                
                
                instance.setValue(atributos.get(1), rs.getDouble("recaudacion_mundial"));
                
                java.sql.Date fecha = rs.getDate("fecha_estreno");
                int mes = fecha.toLocalDate().getMonthValue() - 1; 
                instance.setValue(atributos.get(2), valoresMeses.get(mes));
                
                int metascore = rs.getInt("metascore");
                String critica;
                if (metascore >= 80) critica = "excelente";
                else if (metascore >= 60) critica = "buena";
                else if (metascore >= 40) critica = "regular";
                else critica = "mala";
                instance.setValue(atributos.get(3), critica);
                
                instance.setDataset(data);
                data.add(instance);
                
                // Mostrar película cargada
                System.out.println("Película: " + rs.getString("titulo") + 
                                 " | Director: " + director + 
                                 " | Recaudación: $" + rs.getDouble("recaudacion_mundial") + "M" +
                                 " | Metascore: " + metascore + " (" + critica + ")");
            }

            // 3.1 ANÁLISIS EXPLORATORIO
            System.out.println("\n=== ANÁLISIS EXPLORATORIO ===");
            System.out.println("CANTIDAD DE PELÍCULAS: " + data.numInstances());
            System.out.println("CANTIDAD DE ATRIBUTOS: " + data.numAttributes());
            System.out.println("\nDATASET COMPLETO:");
            for (int i = 0; i < data.numInstances(); i++) {
                System.out.println("Instancia " + (i+1) + ": " + data.instance(i));
            }

            // 4. IMPLEMENTACIÓN DEL MODELO DE CLASIFICACIÓN
            
            // 4.1 Construcción del modelo
            Classifier model = new J48();
            model.buildClassifier(data);
            
            // 4.2 Creación de muestra para predicción
            Instance muestra = new DenseInstance(data.numAttributes());
            muestra.setValue(atributos.get(0), "Christopher Nolan"); // director
            muestra.setValue(atributos.get(1), 850.0); // recaudación en millones
            muestra.setValue(atributos.get(2), "Julio"); // mes de estreno
            muestra.setDataset(data);
            
            
            double indice = model.classifyInstance(muestra);
            String prediccion = data.classAttribute().value((int) indice);
            
            System.out.println("\n=== RESULTADO DE PREDICCIÓN ===");
            System.out.println("Película de prueba:");
            System.out.println("- Director: Christopher Nolan");
            System.out.println("- Recaudación estimada: $850M");
            System.out.println("- Mes de estreno: Julio");
            System.out.println("Predicción de crítica: " + prediccion.toUpperCase());
            
            System.out.println("\n=== ÁRBOL DE DECISIÓN GENERADO ===");
            System.out.println(model.toString());
            
            rs.close();
            ps.close();
            cn.close();
            
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            e.printStackTrace();
        }
    }
}