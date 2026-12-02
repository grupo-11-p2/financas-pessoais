import javax.swing.*;
import java.awt.*;

public class PainelCategorias extends JPanel {

    public PainelCategorias() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Categorias");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.add(new JLabel("Nome da Categoria:"));
        form.add(new JTextField(20));
        form.add(new JButton("Salvar"));

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.NORTH);
        add(topo, BorderLayout.CENTER);
    }
}