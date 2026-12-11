package petcare.data;

import petcare.model.Usuario;

/**
 * Mantém os dados do usuário autenticado na sessão atual.
 */
public class SessaoUsuario {

    private static Usuario usuarioLogado;

    public static void setUsuarioLogado(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static String getNomeUsuario() {
        return usuarioLogado != null ? usuarioLogado.getNome() : "Usuário";
    }

    public static String getPerfil() {
        return usuarioLogado != null ? usuarioLogado.getPerfil() : "Atendente";
    }

    public static boolean isAdmin() {
        return usuarioLogado != null && usuarioLogado.isAdmin();
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}
