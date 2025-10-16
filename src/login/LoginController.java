package login;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.util.regex.Pattern;

public class LoginController {
    
    @FXML
    private TextField txtUsuario;
    
    @FXML
    private PasswordField txtContrasena;
    
    @FXML
    private Button btnMostrarContrasena;
    
    @FXML
    private Button btnIniciarSesion;
    
    @FXML
    private Hyperlink linkRecuperarContrasena;
    
    @FXML
    private Label lblMensaje;
    
    private boolean contrasenaVisible = false;
    private TextField txtContrasenaVisible;
    
    private static final Pattern PATRON_USUARIO = Pattern.compile("^[a-zA-Z0-9_]{5,20}$");
    private static final Pattern PATRON_CONTRASENA = Pattern.compile("^(?=.*[0-9])(?=.*[A-Z])(?=.*[a-z])(?=.*[@#$%*\\-]).{8,}$");
    
    @FXML
    public void initialize() {
        configurarEventos();
    }
 
    private void configurarEventos() {
        txtUsuario.textProperty().addListener((obs, oldVal, newVal) -> validarCampo(newVal, this::validarUsuario));
        txtContrasena.textProperty().addListener((obs, oldVal, newVal) -> validarCampo(newVal, this::validarContrasena));
    }
    
    private void validarCampo(String valor, java.util.function.Function<String, String> validador) {
        if (lblMensaje.isVisible()) {
            ocultarMensaje();
        }
        
        if (valor != null && !valor.trim().isEmpty()) {
            String error = validador.apply(valor.trim());
            if (error != null) {
                mostrarMensaje(error, true);
            } else {
                ocultarMensaje();
            }
        } else {
            ocultarMensaje();
        }
    }
    
    @FXML
    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = contrasenaVisible ? txtContrasenaVisible.getText() : txtContrasena.getText();
        
        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mostrarMensaje("Por favor, complete todos los campos.", true);
            return;
        }
        
        if (autenticarUsuario(usuario, contrasena)) {
            mostrarMensaje("¡Inicio de sesión exitoso!", false);
            abrirVentanaPrincipal();
        } else {
            mostrarMensaje("Credenciales incorrectas. Verifique su usuario y contraseña.", true);
        }
    }

    private String validarUsuario(String usuario) {
        if (usuario.length() < 5) {
            return "El usuario debe tener mínimo 5 caracteres.";
        }
        if (usuario.length() > 20) {
            return "El usuario debe tener máximo 20 caracteres.";
        }
        if (!PATRON_USUARIO.matcher(usuario).matches()) {
            return "El usuario solo puede contener letras, números y guiones bajos.";
        }
        return null;
    }
    
    private String validarContrasena(String contrasena) {
        if (!PATRON_CONTRASENA.matcher(contrasena).matches()) {
            return "La contraseña debe contener:\n" +
                   "• Mínimo 1 dígito numérico (0-9)\n" +
                   "• Mínimo 1 letra mayúscula (A-Z)\n" +
                   "• Mínimo 1 letra minúscula (a-z)\n" +
                   "• Mínimo 1 carácter especial (@ # $ % * -)";
        }
        return null;
    }
    
    private boolean autenticarUsuario(String usuario, String contrasena) {
        try {
            credentialsManager jsonManager = credentialsManager.getInstance();
            User user = jsonManager.authenticateUser(usuario, contrasena);
            
            if (user != null) {
                emailService emailService = new emailService();
                emailService.sendLoginConfirmationEmail(user.getEmail(), user.getUsername());
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error en autenticación: " + e.getMessage());
        }
        return false;
    }
    
    @FXML
    private void togglePasswordVisibility() {
        if (!contrasenaVisible) {
            String contrasena = txtContrasena.getText();
            txtContrasenaVisible = new TextField(contrasena);
            txtContrasenaVisible.setPromptText("Ingrese su contraseña");
            txtContrasenaVisible.setPrefHeight(40.0);
            txtContrasenaVisible.setPrefWidth(400.0);
            txtContrasenaVisible.setMaxWidth(400.0);
            txtContrasenaVisible.setMinWidth(400.0);
            txtContrasenaVisible.setStyle("-fx-font-size: 14px;");
            
            HBox parent = (HBox) txtContrasena.getParent();
            int index = parent.getChildren().indexOf(txtContrasena);
            parent.getChildren().set(index, txtContrasenaVisible);
            
            btnMostrarContrasena.setText("🙈");
            contrasenaVisible = true;
        } else {
            String contrasena = txtContrasenaVisible.getText();
            txtContrasena.setText(contrasena);
            
            HBox parent = (HBox) txtContrasenaVisible.getParent();
            int index = parent.getChildren().indexOf(txtContrasenaVisible);
            parent.getChildren().set(index, txtContrasena);
            
            btnMostrarContrasena.setText("👁");
            contrasenaVisible = false;
        }
    }
    
    @FXML
    private void recuperarContrasena() {
        Dialog<String> dialog = new Dialog<>();
        
        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("ejemplo@correo.com");
        txtCorreo.setPrefWidth(300.0);
        
        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Ingrese su dirección de correo electrónico registrada:"),
            txtCorreo
        );
        content.setPadding(new javafx.geometry.Insets(20));
        
        ButtonType btnEnviar = new ButtonType("Enviar", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        
        configurarDialogo(dialog, "Recuperar Contraseña", "Ingrese su correo electrónico", content, btnEnviar, btnCancelar);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnEnviar) {
                String correo = txtCorreo.getText().trim();
                if (correo.isEmpty()) {
                    mostrarMensaje("Por favor, ingrese su correo electrónico.", true);
                    return null;
                }
                if (!validarCorreo(correo)) {
                    mostrarMensaje("Por favor, ingrese un correo electrónico válido.", true);
                    return null;
                }
                return correo;
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(correo -> {
            try {
                credentialsManager jsonManager = credentialsManager.getInstance();
                User user = jsonManager.findUserByEmail(correo);
                
                if (user != null) {
                    String verificationCode = jsonManager.createVerificationCode(user.getEmail());
                    
                    if (verificationCode != null) {
                        emailService emailService = new emailService();
                        boolean emailSent = emailService.sendPasswordResetEmail(
                            user.getEmail(), 
                            user.getUsername(), 
                            verificationCode
                        );
                        
                        if (emailSent) {
                            mostrarDialogoVerificacion(user, verificationCode);
                        } else {
                            mostrarMensaje("Error al enviar el email. Intente nuevamente.", true);
                        }
                    } else {
                        mostrarMensaje("Error al generar el código de verificación.", true);
                    }
                } else {
                    mostrarMensaje("No se encontró un usuario con ese correo electrónico.", true);
                }
            } catch (Exception e) {
                System.err.println("Error en recuperación de contraseña: " + e.getMessage());
                mostrarMensaje("Error en el proceso de recuperación. Intente nuevamente.", true);
            }
        });
    }
    
    private boolean validarCorreo(String correo) {
        String patron = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
        return correo.matches(patron);
    }
    
    private void mostrarMensaje(String mensaje, boolean esError) {
        lblMensaje.setText(mensaje);
        lblMensaje.setTextFill(esError ? Color.RED : Color.GREEN);
        lblMensaje.setVisible(true);
    }
    
    private void ocultarMensaje() {
        lblMensaje.setVisible(false);
    }
    
    private void configurarDialogo(Dialog<String> dialog, String titulo, String header, VBox content, ButtonType... botones) {
        dialog.setTitle(titulo);
        dialog.setHeaderText(header);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(botones);
    }

    private void mostrarDialogoVerificacion(User user, String verificationCode) {
        Dialog<String> dialog = new Dialog<>();
        
        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("123456");
        txtCodigo.setPrefWidth(200.0);
        txtCodigo.setStyle("-fx-font-size: 18px; -fx-alignment: center;");
        
        VBox content = new VBox(15);
        content.getChildren().addAll(
            new Label("Se ha enviado un código de 6 dígitos a tu correo electrónico."),
            new Label("Ingresa el código para continuar:"),
            txtCodigo
        );
        content.setPadding(new javafx.geometry.Insets(20));
        
        ButtonType btnVerificar = new ButtonType("Verificar", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        
        configurarDialogo(dialog, "Verificación de Código", "Ingrese el código de verificación", content, btnVerificar, btnCancelar);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnVerificar) {
                String codigo = txtCodigo.getText().trim();
                if (codigo.isEmpty()) {
                    mostrarMensaje("Por favor, ingrese el código de verificación.", true);
                    return null;
                }
                if (codigo.length() != 6 || !codigo.matches("\\d{6}")) {
                    mostrarMensaje("El código debe ser de 6 dígitos numéricos.", true);
                    return null;
                }
                return codigo;
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(codigo -> {
            try {
                credentialsManager jsonManager = credentialsManager.getInstance();
                boolean codigoValido = jsonManager.verifyCode(user.getEmail(), codigo);
                
                if (codigoValido) {
                    mostrarDialogoNuevaContrasena(user);
                } else {
                    mostrarMensaje("Código inválido o expirado. Intente nuevamente.", true);
                }
            } catch (Exception e) {
                System.err.println("Error al verificar código: " + e.getMessage());
                mostrarMensaje("Error al verificar el código. Intente nuevamente.", true);
            }
        });
    }
    
    private void mostrarDialogoNuevaContrasena(User user) {
        Dialog<String> dialog = new Dialog<>();
        
        PasswordField txtNuevaContrasena = new PasswordField();
        PasswordField txtConfirmarContrasena = new PasswordField();
        
        txtNuevaContrasena.setPromptText("Nueva contraseña");
        txtConfirmarContrasena.setPromptText("Confirmar contraseña");
        
        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("Ingrese su nueva contraseña:"),
            txtNuevaContrasena,
            new Label("Confirme su nueva contraseña:"),
            txtConfirmarContrasena
        );
        content.setPadding(new javafx.geometry.Insets(20));
        
        ButtonType btnCambiar = new ButtonType("Cambiar", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        
        configurarDialogo(dialog, "Nueva Contraseña", "Ingrese su nueva contraseña", content, btnCambiar, btnCancelar);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnCambiar) {
                String nuevaContrasena = txtNuevaContrasena.getText();
                String confirmarContrasena = txtConfirmarContrasena.getText();
                
                if (nuevaContrasena.isEmpty() || confirmarContrasena.isEmpty()) {
                    mostrarMensaje("Por favor, complete todos los campos.", true);
                    return null;
                }
                
                if (!nuevaContrasena.equals(confirmarContrasena)) {
                    mostrarMensaje("Las contraseñas no coinciden.", true);
                    return null;
                }
                
                String errorContrasena = validarContrasena(nuevaContrasena);
                if (errorContrasena != null) {
                    mostrarMensaje(errorContrasena, true);
                    return null;
                }
                
                return nuevaContrasena;
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(nuevaContrasena -> {
            try {
                credentialsManager jsonManager = credentialsManager.getInstance();
                boolean actualizado = jsonManager.updatePassword(user.getEmail(), nuevaContrasena);
                
                if (actualizado) {
                    Alert confirmacion = new Alert(AlertType.INFORMATION);
                    confirmacion.setTitle("Contraseña Actualizada");
                    confirmacion.setHeaderText("Proceso Completado");
                    confirmacion.setContentText("Su contraseña ha sido actualizada exitosamente.\n" +
                                             "Ya puede iniciar sesión con su nueva contraseña.");
                    confirmacion.showAndWait();
                } else {
                    mostrarMensaje("Error al actualizar la contraseña. Intente nuevamente.", true);
                }
            } catch (Exception e) {
                System.err.println("Error al actualizar contraseña: " + e.getMessage());
                mostrarMensaje("Error al actualizar la contraseña. Intente nuevamente.", true);
            }
        });
    }

    private void abrirVentanaPrincipal() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Bienvenido");
        alert.setHeaderText("Acceso Exitoso");
        alert.setContentText("¡Bienvenido al Sistema de Gestión Empresarial!\n" +
                           "Aquí se abriría la ventana principal del sistema.");
        alert.showAndWait();
    }
}