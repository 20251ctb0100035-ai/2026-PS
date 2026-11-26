import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaLivros extends JFrame {

    private final LivroDAO dao = new LivroDAO();
    private final DefaultTableModel modeloTabela;
    private final JTable tabela;
    private final JTextField campoBusca = new JTextField(15);
    private final JLabel status = new JLabel("Pronto.");

    public TelaLivros() {
        super("BiblioTech - Acervo de Livros");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoBuscarId = new JButton("Buscar ID");
        JButton botaoBuscarTitulo = new JButton("Buscar Titulo");
        JButton botaoListarTodos = new JButton("Listar todos");
        JButton botaoNovo = new JButton("Novo livro");

        controles.add(new JLabel("Busca:"));
        controles.add(campoBusca);
        controles.add(botaoBuscarId);
        controles.add(botaoBuscarTitulo);
        controles.add(botaoListarTodos);
        controles.add(botaoNovo);

        add(controles, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Titulo", "Autor", "Ano", "Situacao"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(status, BorderLayout.SOUTH);

        botaoBuscarId.addActionListener(e -> buscarLivroPorId());
        botaoBuscarTitulo.addActionListener(e -> buscarPorTitulo());
        botaoListarTodos.addActionListener(e -> carregarLivros());
        botaoNovo.addActionListener(e -> novoLivro());

        carregarLivros();
    }

    private void carregarLivros() {
        try {
            List<Livro> livros = dao.listarLivros();
            preencherTabela(livros);
            status.setText(livros.size() + " livro(s) no acervo.");
        } catch (PersistenciaException e) {
            status.setText("Erro ao conectar ao banco.");
            JOptionPane.showMessageDialog(
                    this,
                    "Nao foi possivel carregar os livros. Verifique o MariaDB.",
                    "Erro de conexao",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void buscarLivroPorId() {
        String texto = campoBusca.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe um ID.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O ID deve ser um numero inteiro.");
            return;
        }

        Livro livro;
        try {
            livro = dao.buscarLivroPorId(id);
        } catch (PersistenciaException e) {
            status.setText("Erro ao consultar o banco.");
            JOptionPane.showMessageDialog(
                    this,
                    "Nao foi possivel buscar o livro. Verifique a conexao com o MariaDB.",
                    "Erro de conexao",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        modeloTabela.setRowCount(0);
        if (livro != null) {
            adicionarLinha(livro);
            status.setText("1 livro encontrado.");
        } else {
            status.setText("Livro nao encontrado.");
            JOptionPane.showMessageDialog(this, "Livro nao encontrado.");
        }
    }

    private void buscarPorTitulo() {
        String texto = campoBusca.getText().trim();
        if (texto.isEmpty()) {
            carregarLivros();
            return;
        }

        List<Livro> encontrados;
        try {
            encontrados = dao.buscarLivrosPorTitulo(texto);
        } catch (PersistenciaException e) {
            status.setText("Erro ao consultar o banco.");
            JOptionPane.showMessageDialog(
                    this,
                    "Nao foi possivel buscar os livros. Verifique a conexao com o MariaDB.",
                    "Erro de conexao",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        preencherTabela(encontrados);
        status.setText(encontrados.size() + " livro(s) encontrado(s).");
    }

    private void novoLivro() {
        new TelaCadastroLivro(this).setVisible(true);
        carregarLivros();
    }

    private void preencherTabela(List<Livro> livros) {
        modeloTabela.setRowCount(0);
        for (Livro l : livros) {
            adicionarLinha(l);
        }
    }

    private void adicionarLinha(Livro l) {
        modeloTabela.addRow(new Object[]{
                l.getId(),
                l.getTitulo(),
                l.getAutor(),
                l.getAno(),
                l.isDisponivel() ? "Disponivel" : "Emprestado"
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLivros().setVisible(true));
    }
}