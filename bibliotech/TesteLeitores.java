/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TesteLeitores.java
 * Autor     : Anthony Pagani
 * Descricao : confere, contra o banco, o cadastro de leitores (Aula 48).
 */

import java.util.List;

public class TesteLeitores {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram = passaram + 1;
            System.out.println("OK     " + requisito);
        } else {
            falharam = falharam + 1;
            System.out.println("FALHOU " + requisito);
        }
    }

    public static void main(String[] args) {
        LeitorDAO dao = new LeitorDAO();
        String matricula = "TESTE-48";

        Leitor sobra = dao.buscarLeitorPorMatricula(matricula);
        if (sobra != null) {
            dao.excluirLeitor(sobra.getId());
        }

        boolean salvou = dao.adicionarLeitor("Leitor de Teste", matricula, 2);
        verificar("RF02 leitor de teste salvo", salvou);

        Leitor doBanco = dao.buscarLeitorPorMatricula(matricula);
        verificar("RF02 leitor cadastrado aparece na busca por matricula", doBanco != null);
        verificar("RF02 leitor vem do banco com o id que o banco deu", doBanco != null && doBanco.getId() > 0);
        verificar("RF02 leitor vem do banco com o limite escolhido", doBanco != null && doBanco.getLimiteEmprestimos() == 2);
        verificar("RF02 leitor que vem do banco pode pegar livro", doBanco != null && doBanco.podePegarEmprestado());

        boolean duplicado = dao.adicionarLeitor("Outra Pessoa", matricula, 3);
        verificar("RF02 matricula repetida e recusada", !duplicado);

        boolean naLista = false;
        for (Leitor leitor : dao.listarLeitores()) {
            if (matricula.equals(leitor.getMatricula())) {
                naLista = true;
            }
        }
        verificar("RF02 leitor cadastrado aparece na listagem", naLista);

        if (doBanco != null) {
            dao.excluirLeitor(doBanco.getId());
        }
        verificar("RF02 o teste limpou o que criou", dao.buscarLeitorPorMatricula(matricula) == null);

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }
}