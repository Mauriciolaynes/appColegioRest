package Model;

public class Usuario {
    private int id_usuario;
    private String codigo;
    private String nombre;
    private String email;
    private String password;
    private int id_rol;
    private boolean estado;
    private String telefono_whatsapp; // ej: 51999999999 (con código de país)
    private String whatsapp_apikey;   // API key de CallMeBot

    public Usuario() {}

    public int getId_usuario() { return id_usuario; }
    public void setId_usuario(int id_usuario) { this.id_usuario = id_usuario; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getId_rol() { return id_rol; }
    public void setId_rol(int id_rol) { this.id_rol = id_rol; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public String getTelefono_whatsapp() { return telefono_whatsapp; }
    public void setTelefono_whatsapp(String telefono_whatsapp) { this.telefono_whatsapp = telefono_whatsapp; }

    public String getWhatsapp_apikey() { return whatsapp_apikey; }
    public void setWhatsapp_apikey(String whatsapp_apikey) { this.whatsapp_apikey = whatsapp_apikey; }
}