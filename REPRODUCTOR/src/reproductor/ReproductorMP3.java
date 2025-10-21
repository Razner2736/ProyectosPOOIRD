package reproductor;

import javazoom.jl.player.Player; // Librería para reproducir archivos MP3 locales
import java.io.FileInputStream; // Para leer archivos MP3 desde disco
import java.util.ArrayList; // Para manejar listas dinámicas de canciones
import javax.swing.DefaultListModel; // Para mostrar listas de canciones en JList
import java.net.HttpURLConnection; // Para hacer peticiones HTTP a APIs
import java.net.URL; // Para manejar URLs
import java.io.BufferedReader; // Para leer la respuesta de la API
import java.io.InputStreamReader; // Para leer la respuesta línea por línea
import org.json.JSONArray; // Para manejar arrays JSON
import org.json.JSONObject; // Para manejar objetos JSON

// JavaFX imports (para reproducir previews online)
import javafx.embed.swing.JFXPanel; // Inicializa el entorno JavaFX en Swing
import javafx.scene.media.Media; // Representa un archivo de audio/video
import javafx.scene.media.MediaPlayer; // Reproduce un Media

public class ReproductorMP3 extends javax.swing.JFrame {

    // ----- VARIABLES PRINCIPALES -----
    private Player player; // Reproductor de MP3 local
    private Thread hiloReproduccion; // Hilo para que la reproducción no congele la interfaz
    private ArrayList<canciones> listaCanciones; // Lista de canciones locales
    private int indiceActual = 0; // Guarda la canción actualmente seleccionada
    private boolean enPausa = false; // Estado de pausa de la canción local
    private long pausaFrame = 0; // Punto exacto donde se pausó la canción local
    private FileInputStream fis; // Flujo de archivo del MP3 local

// JavaFX MediaPlayer para previews en línea
    private MediaPlayer mediaPlayer;

//---------CONSTRUCTOR--------//
    public ReproductorMP3() {
        initComponents(); // Inicializa todos los componentes de la interfaz creados en NetBeans
        setTitle("Reproductor MP3"); // Título de la ventana
        setLocationRelativeTo(null); // Centra la ventana en la pantalla

        // Inicializar JavaFX toolkit para poder usar MediaPlayer
        new JFXPanel();

        // Cargar la lista de canciones locales
        inicializarReproductor();
    }

    // ----- INICIALIZAR LISTA DE CANCIONES -----
    private void inicializarReproductor() {
        listaCanciones = new ArrayList<>();

        listaCanciones.add(new canciones("Let down - Radiohead", "D:\\POO\\canciones\\Let down - Radiohead.mp3"));
        listaCanciones.add(new canciones("i think about you all the time - Deftones", "D:\\POO\\canciones\\i think about you all the time - Deftones.mp3"));
        listaCanciones.add(new canciones("Nutshell - Alice in chains", "D:\\POO\\canciones\\Nutshell - Alice in chains.mp3"));
        listaCanciones.add(new canciones("Se preparó - Ozuna", "D:\\POO\\canciones\\Se preparó - Ozuna.mp3"));
        listaCanciones.add(new canciones("No me destruyas - Zoé", "D:\\POO\\canciones\\No me destruyas - Zoé.mp3"));
        listaCanciones.add(new canciones("Los dioses ocultos - Caifanes", "D:\\POO\\canciones\\Los dioses ocultos - Caifanes.mp3"));
        listaCanciones.add(new canciones("Visita - Enjambre", "D:\\POO\\canciones\\Visita - Enjambre.mp3"));
        listaCanciones.add(new canciones("Dulce Soledad - Enjambre", "D:\\POO\\canciones\\Dulce Soledad - Enjambre.mp3"));
        listaCanciones.add(new canciones("Forty Six & 2 - TOOL", "D:\\POO\\canciones\\Forty Six & 2 - TOOL.mp3"));
        listaCanciones.add(new canciones("DᐳEᐳAᐳTᐳHᐳMᐳEᐳTᐳAᐳL - PANCHIKO", "D:\\POO\\canciones\\DᐳEᐳAᐳTᐳHᐳMᐳEᐳTᐳAᐳL - PANCHIKO.mp3"));

        DefaultListModel<String> modelo = new DefaultListModel<>();
        for (canciones c : listaCanciones) {
            modelo.addElement(c.getTitulo());
        }

        listacanciones.setModel(modelo);
        lblCancion.setText("Listo para reproducir: " + listaCanciones.get(indiceActual).getTitulo());
    }

    // ----- MÉTODOS DE REPRODUCCIÓN LOCAL -----
    private void reproducir() {
        try {
            // Si el usuario selecciona otra canción manualmente
            if (listacanciones.getSelectedIndex() != -1) {
                indiceActual = listacanciones.getSelectedIndex();
            }

            // Si la canción estaba pausada
            if (enPausa) {
                enPausa = false;
                fis = new FileInputStream(listaCanciones.get(indiceActual).getRuta());
                fis.skip(pausaFrame); // Saltar al punto donde se pausó
                player = new Player(fis);
                lblCancion.setText("Reanudando: " + listaCanciones.get(indiceActual).getTitulo());
            } else {
                detener(); // Detener cualquier reproducción previa
                fis = new FileInputStream(listaCanciones.get(indiceActual).getRuta());
                player = new Player(fis);
                lblCancion.setText("Reproduciendo: " + listaCanciones.get(indiceActual).getTitulo());
            }

            // Reproducir en un hilo para no bloquear la interfaz
            hiloReproduccion = new Thread(() -> {
                try {
                    player.play();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            hiloReproduccion.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pausar() {
        try {
            if (player != null) {
                pausaFrame = fis.getChannel().position(); // Guardar posición actual
                enPausa = true; // Cambiar estado a pausado
                player.close(); // Pausar
                lblCancion.setText("Pausado: " + listaCanciones.get(indiceActual).getTitulo());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void detener() {
        try {
            if (player != null) {
                player.close(); // Detener canción local
            }
            if (hiloReproduccion != null && hiloReproduccion.isAlive()) {
                hiloReproduccion.interrupt(); // Interrumpir hilo
            }
            if (mediaPlayer != null) {
                mediaPlayer.stop(); // Detener preview online
            }
            pausaFrame = 0; // Resetear pausa
            enPausa = false;
            lblCancion.setText("Detenido");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void siguiente() {
        indiceActual = (indiceActual + 1) % listaCanciones.size(); // Avanzar índice
        listacanciones.setSelectedIndex(indiceActual);
        reproducir();
    }

    private void anterior() {
        indiceActual = (indiceActual - 1 + listaCanciones.size()) % listaCanciones.size(); // Retroceder índice
        listacanciones.setSelectedIndex(indiceActual);
        reproducir();
    }

    // ----- MÉTODO DE BÚSQUEDA EN LÍNEA -----
    private void buscarMusicaOnline() {
        String termino = txtBuscar.getText().trim(); // Tomar texto del buscador
        if (termino.isEmpty()) {
            lblCancion2.setText("Escribe algo para buscar.");
            return;
        }

        try {
            // Hacer petición HTTP al API de iTunes
            String urlStr = "https://itunes.apple.com/search?term=" + termino.replace(" ", "+") + "&limit=10";
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder respuesta = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                respuesta.append(inputLine);
            }
            in.close();

            JSONObject json = new JSONObject(respuesta.toString());
            JSONArray resultados = json.getJSONArray("results");

            // Crear modelo para la lista online
            DefaultListModel<String> modelo = new DefaultListModel<>();
            ArrayList<String> previews = new ArrayList<>();

            for (int i = 0; i < resultados.length(); i++) {
                JSONObject item = resultados.getJSONObject(i);
                // Saltar items que no tengan trackName o artistName
                if (!item.has("trackName") || !item.has("artistName")) {
                    continue;
                }

                modelo.addElement(item.getString("trackName") + " - " + item.getString("artistName"));
                previews.add(item.optString("previewUrl", "")); // Guardar URL de preview
            }

            if (modelo.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "No se encontraron canciones válidas con ese término.",
                        "Sin resultados",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);
                lblCancion2.setText("Sin resultados para: " + termino);
                return;
            }

            listaOnline.setModel(modelo); // Mostrar resultados en JList

            // Listener para reproducir preview al seleccionar
            listaOnline.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    int index = listaOnline.getSelectedIndex();
                    if (index != -1 && !previews.get(index).isEmpty()) {
                        reproducirPreview(previews.get(index));
                    } else {
                        lblCancion2.setText("No hay preview disponible para esta canción.");
                    }
                }
            });

            lblCancion2.setText("Resultados de: " + termino);

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Error al buscar canciones en línea. Revisa tu conexión o intenta de nuevo.",
                    "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            lblCancion2.setText("Error al buscar canciones en línea.");
        }
    }

    // ----- REPRODUCIR PREVIEW ONLINE -----
    private void reproducirPreview(String urlPreview) {
        System.out.println("URL:" + urlPreview); // Mostrar URL en consola para debug
        try {
            // Detener preview anterior si existe
            if (mediaPlayer != null) {
                javafx.application.Platform.runLater(() -> mediaPlayer.stop());
            }

            lblCancion2.setText("Reproduciendo desde:" + urlPreview); // Mensaje en el lbl 

            // Ejecutar MediaPlayer en hilo JavaFX
            javafx.application.Platform.runLater(() -> {
                try {
                    Media media = new Media(urlPreview); // Crear Media desde URL
                    mediaPlayer = new MediaPlayer(media); // Crear MediaPlayer
                    mediaPlayer.play(); // Reproducir
                } catch (Exception e) {
                    e.printStackTrace();
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "No se pudo reproducir el preview.",
                            "Error de reproducción",
                            javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jOptionPane1 = new javax.swing.JOptionPane();
        jPanel1 = new javax.swing.JPanel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();
        btnPlay = new javax.swing.JButton();
        btnStop = new javax.swing.JButton();
        lblCancion = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        listacanciones = new javax.swing.JList<>();
        jButton1 = new javax.swing.JButton();
        btnBuscarAPI = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        listaOnline = new javax.swing.JList<>();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        lblCancion2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 51, 102)));

        btnPrev.setFont(new java.awt.Font("Cambria", 3, 14)); // NOI18N
        btnPrev.setText("Anterior");
        btnPrev.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), new java.awt.Color(153, 153, 153), new java.awt.Color(153, 153, 153)));
        btnPrev.setPreferredSize(new java.awt.Dimension(60, 24));
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        btnNext.setFont(new java.awt.Font("Cambria", 3, 14)); // NOI18N
        btnNext.setText("Siguiente");
        btnNext.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), new java.awt.Color(153, 153, 153), new java.awt.Color(153, 153, 153)));
        btnNext.setPreferredSize(new java.awt.Dimension(60, 24));
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        btnPlay.setText("▶");
        btnPlay.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), new java.awt.Color(153, 153, 153), new java.awt.Color(153, 153, 153)));
        btnPlay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlayActionPerformed(evt);
            }
        });

        btnStop.setText("⏹");
        btnStop.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), new java.awt.Color(153, 153, 153), new java.awt.Color(153, 153, 153)));
        btnStop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStopActionPerformed(evt);
            }
        });

        lblCancion.setFont(new java.awt.Font("Cambria", 3, 14)); // NOI18N
        lblCancion.setForeground(new java.awt.Color(255, 255, 255));
        lblCancion.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        listacanciones.setBackground(new java.awt.Color(0, 0, 0));
        listacanciones.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(204, 0, 0)));
        listacanciones.setForeground(new java.awt.Color(255, 255, 255));
        listacanciones.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "I think about you all the time - Deftones", "Let down - Radiohead", "Nutshell - Alice in chains", "Se preparó - Ozuna", "No me destruyas - Zoé" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(listacanciones);

        jButton1.setText("||");
        jButton1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), new java.awt.Color(153, 153, 153), new java.awt.Color(153, 153, 153)));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        btnBuscarAPI.setFont(new java.awt.Font("Cambria", 1, 14)); // NOI18N
        btnBuscarAPI.setText("Buscar musica en linea");
        btnBuscarAPI.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(0, 0, 0), new java.awt.Color(0, 0, 0), new java.awt.Color(153, 153, 153), new java.awt.Color(153, 153, 153)));
        btnBuscarAPI.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarAPIActionPerformed(evt);
            }
        });

        txtBuscar.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        txtBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarActionPerformed(evt);
            }
        });

        jLabel1.setText("Escribe el artista que deseas escuchar");

        listaOnline.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Busca un artista" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane2.setViewportView(listaOnline);

        jSeparator1.setBackground(new java.awt.Color(0, 0, 0));
        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));
        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);

        jLabel3.setFont(new java.awt.Font("Cambria Math", 3, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("REPRODUCTOR  EN LINEA");

        lblCancion2.setFont(new java.awt.Font("Cambria", 3, 14)); // NOI18N
        lblCancion2.setForeground(new java.awt.Color(255, 255, 255));
        lblCancion2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel4.setFont(new java.awt.Font("Cambria Math", 3, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("REPRODUCTOR LOCAL ");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(25, 25, 25)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(29, 29, 29)
                                        .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnPlay, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(18, 18, 18)
                                .addComponent(btnStop, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(67, 67, 67)
                                .addComponent(lblCancion, javax.swing.GroupLayout.PREFERRED_SIZE, 322, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(27, 27, 27))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(134, 134, 134)))
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(77, 77, 77)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnBuscarAPI, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(42, 42, 42)
                                .addComponent(lblCancion2, javax.swing.GroupLayout.PREFERRED_SIZE, 322, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 47, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(84, 84, 84))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(106, 106, 106)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel3))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jLabel4)
                        .addGap(27, 27, 27)
                        .addComponent(lblCancion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPlay)
                            .addComponent(jButton1)
                            .addComponent(btnStop))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnBuscarAPI)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCancion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPlayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlayActionPerformed
        reproducir();
    }//GEN-LAST:event_btnPlayActionPerformed

    private void btnStopActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStopActionPerformed
        detener();
    }//GEN-LAST:event_btnStopActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        siguiente();
    }//GEN-LAST:event_btnNextActionPerformed

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        anterior();
    }//GEN-LAST:event_btnPrevActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        pausar();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnBuscarAPIActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarAPIActionPerformed
        buscarMusicaOnline();
    }//GEN-LAST:event_btnBuscarAPIActionPerformed

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
        //--
    }//GEN-LAST:event_txtBuscarActionPerformed

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new ReproductorMP3().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscarAPI;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPlay;
    private javax.swing.JButton btnPrev;
    private javax.swing.JButton btnStop;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JOptionPane jOptionPane1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblCancion;
    private javax.swing.JLabel lblCancion2;
    private javax.swing.JList<String> listaOnline;
    private javax.swing.JList<String> listacanciones;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
