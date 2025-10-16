package login;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class credentialsManager {
    private static credentialsManager instance;
    private static final String CREDENTIALS_FILE = "credentials.json";
    private static final String VERIFICATION_CODES_FILE = "verification_codes.json";
    private ObjectMapper objectMapper;
    private CredentialsData credentialsData;
    private Map<String, VerificationCode> verificationCodes;
    
    public static class CredentialsData {
        public List<UserData> users = new ArrayList<>();
    }
    
    public static class UserData {
        public String username;
        public String password;
        public String email;
    }
    
    public static class VerificationCode {
        public String code;
        public String email;
        public long createdAt;
        public long expiresAt;
        public boolean used = false;
    }
    
    private credentialsManager() {
        objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        verificationCodes = new ConcurrentHashMap<>();
        loadCredentials();
        loadVerificationCodes();
        createDefaultUsers();
    }
    
    public static credentialsManager getInstance() {
        if (instance == null) {
            instance = new credentialsManager();
        }
        return instance;
    }

    private void loadCredentials() {
        try {
            File file = new File(CREDENTIALS_FILE);
            if (file.exists()) {
                credentialsData = objectMapper.readValue(file, CredentialsData.class);
            } else {
                credentialsData = new CredentialsData();
            }
        } catch (IOException e) {
            System.err.println("Error al cargar credenciales: " + e.getMessage());
            credentialsData = new CredentialsData();
        }
    }

    private void loadVerificationCodes() {
        try {
            File file = new File(VERIFICATION_CODES_FILE);
            if (file.exists()) {
                Map<String, VerificationCode> loadedCodes = objectMapper.readValue(file, 
                    objectMapper.getTypeFactory().constructMapType(Map.class, String.class, VerificationCode.class));
                verificationCodes.putAll(loadedCodes);
            }
        } catch (IOException e) {
            System.err.println("Error al cargar códigos de verificación: " + e.getMessage());
        }
    }
    
    private void saveCredentials() {
        try {
            objectMapper.writeValue(new File(CREDENTIALS_FILE), credentialsData);
        } catch (IOException e) {
            System.err.println("Error al guardar credenciales: " + e.getMessage());
        }
    }
    
    private void saveVerificationCodes() {
        try {
            objectMapper.writeValue(new File(VERIFICATION_CODES_FILE), verificationCodes);
        } catch (IOException e) {
            System.err.println("Error al guardar códigos de verificación: " + e.getMessage());
        }
    }
    
    private void createDefaultUsers() {
        boolean hasUsers = credentialsData.users.stream()
            .anyMatch(user -> "victorFeria2020".equals(user.username));
        
        if (!hasUsers) {
            UserData defaultUser = new UserData();
            defaultUser.username = "victorFeria2020";
            defaultUser.password = "Fv*12345";
            defaultUser.email = "victorferia2020@gmail.com";
            
            credentialsData.users.add(defaultUser);
            saveCredentials();
            System.out.println("Usuario por defecto creado: victorFeria2020 / Fv*12345");
        }
    }
    
    public User authenticateUser(String username, String password) {
        System.out.println("JsonCredentialsManager.authenticateUser - Usuario: " + username);
        
        for (UserData userData : credentialsData.users) {
            if (userData.username.equals(username) && 
                userData.password.equals(password)) {
                
                User user = new User();
                user.setId(credentialsData.users.indexOf(userData) + 1);
                user.setUsername(userData.username);
                user.setPassword(userData.password);
                user.setEmail(userData.email);
                
                return user;
            }
        }
        
        return null;
    }

    public User findUserByEmail(String email) {
        for (UserData userData : credentialsData.users) {
            if (userData.email.equals(email)) {
                User user = new User();
                user.setId(credentialsData.users.indexOf(userData) + 1);
                user.setUsername(userData.username);
                user.setPassword(userData.password);
                user.setEmail(userData.email);
                return user;
            }
        }
        return null;
    }
    
    public String createVerificationCode(String email) {
        String code = generateVerificationCode();
        VerificationCode verificationCode = new VerificationCode();
        verificationCode.code = code;
        verificationCode.email = email;
        verificationCode.createdAt = System.currentTimeMillis();
        verificationCode.expiresAt = System.currentTimeMillis() + (10 * 60 * 1000); // 10 minutos
        
        verificationCodes.put(email, verificationCode);
        saveVerificationCodes();
        
        return code;
    }

    public boolean verifyCode(String email, String code) {
        VerificationCode verificationCode = verificationCodes.get(email);
        
        if (verificationCode != null && 
            verificationCode.code.equals(code) && 
            !verificationCode.used &&
            System.currentTimeMillis() < verificationCode.expiresAt) {
            
            verificationCode.used = true;
            saveVerificationCodes();
            return true;
        }
        
        return false;
    }

    public boolean updatePassword(String email, String newPassword) {
        for (UserData userData : credentialsData.users) {
            if (userData.email.equals(email)) {
                userData.password = newPassword;
                saveCredentials();
                return true;
            }
        }
        return false;
    }
    
    private String generateVerificationCode() {
        return String.format("%06d", (int)(Math.random() * 1000000));
    }
}