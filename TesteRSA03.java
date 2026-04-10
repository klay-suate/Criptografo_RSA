import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigInteger;


public class TesteRSA03 extends JFrame {
    private JTextField pField, qField, msgField;
    private JButton runButton, clearButton;
    private JTextArea outputArea;

    public TesteRSA03() {
        super("Teste03 RSA  - Klay");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        inputPanel.add(new JLabel("p (primo):"), c);
        c.gridx = 1;
        pField = new JTextField(12);
        inputPanel.add(pField, c);

        c.gridx = 0; c.gridy = 1;
        inputPanel.add(new JLabel("q (primo):"), c);
        c.gridx = 1;
        qField = new JTextField(12);
        inputPanel.add(qField, c);

        c.gridx = 0; c.gridy = 2;
        inputPanel.add(new JLabel("Mensagem (inteiro < n):"), c);
        c.gridx = 1;
        msgField = new JTextField(12);
        inputPanel.add(msgField, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        JPanel buttons = new JPanel();
        runButton = new JButton("Gerar chaves e cripto/decifra");
        clearButton = new JButton("Limpar");
        buttons.add(runButton);
        buttons.add(clearButton);
        inputPanel.add(buttons, c);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(outputArea);

        getContentPane().setLayout(new BorderLayout(8,8));
        getContentPane().add(inputPanel, BorderLayout.NORTH);
        getContentPane().add(scroll, BorderLayout.CENTER);

        // Actions
        runButton.addActionListener(e -> onRun());
        clearButton.addActionListener(e -> {
            pField.setText("");
            qField.setText("");
            msgField.setText("");
            outputArea.setText("");
        });
    }

    private void onRun() {
        outputArea.setText("");
        String pText = pField.getText().trim();
        String qText = qField.getText().trim();
        String mText = msgField.getText().trim();

        if (pText.isEmpty() || qText.isEmpty() || mText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha p, q e a mensagem.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Ler p, q e m como BigInteger
            BigInteger p = new BigInteger(pText);
            BigInteger q = new BigInteger(qText);
            BigInteger m = new BigInteger(mText);

            // Validar primos (teste probabilístico)
            if (!p.isProbablePrime(10)) {
                JOptionPane.showMessageDialog(this, "O valor de p que você digitou não é um número primo.", "Primo inválido", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!q.isProbablePrime(10)) {
                JOptionPane.showMessageDialog(this, "O valor de q que você digitou não é um número primo.", "Primo inválido", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Cálculos
            BigInteger n = p.multiply(q);
            BigInteger phi = (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));

            // escolher e: pequeno e coprimo com phi
            BigInteger e = BigInteger.valueOf(3);
            while (e.compareTo(phi) < 0 && !e.gcd(phi).equals(BigInteger.ONE)) {
                e = e.add(BigInteger.TWO); // tenta ímpares 3,5,7...
            }
            if (!e.gcd(phi).equals(BigInteger.ONE)) {
                JOptionPane.showMessageDialog(this, "Não foi possível encontrar e coprimo com phi.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // d = e^(-1) mod phi
            BigInteger d;
            try {
                d = e.modInverse(phi);
            } catch (ArithmeticException ex) {
                JOptionPane.showMessageDialog(this, "Falha ao calcular d (inverso modular).", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Verificar mensagem < n
            if (m.compareTo(n) >= 0 || m.compareTo(BigInteger.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "A mensagem deve ser um inteiro não negativo e menor que n (" + n + ").", "Mensagem inválida", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Criptografar e decifrar usando modPow
            BigInteger c = m.modPow(e, n);
            BigInteger md = c.modPow(d, n);

            // Construir output passo a passo
            StringBuilder sb = new StringBuilder();
            sb.append("=== CHAVES GERADAS ===\n");
            sb.append("n = ").append(n).append("\n");
            sb.append("phi(n) = ").append(phi).append("\n");
            sb.append("e (pública) = ").append(e).append("\n");
            sb.append("d (privada) = ").append(d).append("\n\n");

            sb.append("__________PASSOS SEGUIDOS PARA A RESOLUÇÃO___________\n\n");

            sb.append("Calcular n\n\n");
            sb.append("n = p . q\n");
            sb.append("n = ").append(p).append(" . ").append(q).append("\n");
            sb.append("n = ").append(n).append("\n");
            sb.append("______________________________________________________\n\n");

            sb.append("Calcular phi(n)\n\n");
            sb.append("phi(n) = (p-1) . (q-1)\n");
            sb.append("phi(n) = (").append(p).append("-1) . (").append(q).append("-1)\n");
            sb.append("phi(n) = ").append(phi).append("\n");
            sb.append("______________________________________________________\n\n");

            sb.append("Valor de [e, d]\n");
            sb.append("e = ").append(e).append("\n");
            sb.append("d = ").append(d).append("\n");
            sb.append("Verificação: e x d mod phi(n) = ");
            sb.append(e.multiply(d).mod(phi)).append("  (deve ser 1)\n");
            sb.append("______________________________________________________\n\n");

            sb.append("Criptografar mensagem\n");
            sb.append("C = m^e modn\n");
            sb.append("m = ").append(m).append("\n");
            sb.append("C = ").append(m).append("^").append(e).append(" mod").append(n).append("\n");
            sb.append("C = ").append(c).append("\n");
            sb.append("______________________________________________________\n\n");

            sb.append("Decifrar mensagem\n");
            sb.append("M = C^d modn\n");
            sb.append("M = ").append(c).append("^").append(d).append(" mod").append(n).append("\n");
            sb.append("M = ").append(md).append("\n");
            sb.append("______________________________________________________\n\n");
            

            if (md.equals(m)) {
                sb.append("Sucesso: a mensagem decifrada é igual à mensagem original.\n");
            } else {
                sb.append("Aviso: a mensagem decifrada difere da original.\n");
            }
            sb.append(" \n");
            sb.append("Devloped by Klayton Antonio Suate\n");

            outputArea.setText(sb.toString());

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Insere apenas números inteiros válidos.", "Formato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Visual no thread da UI
        SwingUtilities.invokeLater(() -> {
            TesteRSA03 app = new TesteRSA03();
            app.setVisible(true);
        });
    }
}