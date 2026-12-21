package hepl.faad.view.GUI;

import com.formdev.flatlaf.FlatDarculaLaf;
import hepl.faad.controller.ClientAchatSecureController;
import hepl.faad.model.entity.Book;
import hepl.faad.network.ClientAchatSecureTCP;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionListener;
import java.security.Security;
import java.util.ArrayList;

public class MainWindowClientAchatSecure {
    private JPanel mainPanel;
    private JTextField JTextFieldLastName;
    private JTextField JTextFieldFirstName;
    private JTextField JTextFieldClientNumber;
    private JButton JButtonConnect;
    private JLabel JLabelLastName;
    private JLabel JLabelFirstName;
    private JLabel JLabelClientNumber;
    private JTextField JTextFieldTitle;
    private JTextField JTextFieldAuthor;
    private JTextField JTextFieldSubject;
    private JLabel JLabelTitle;
    private JLabel JLabelAuthor;
    private JLabel JLabelSubject;
    private JTextField JTextFieldPriceMax;
    private JLabel JLabelPriceMax;
    private JButton JButtonSearchBooks;
    private JTable JTableBooks;
    private JLabel JLabelBookSearch;
    private JLabel JLabelQuantity;
    private JSpinner JSpinnerQuantity;
    private JButton JButtonAdd;
    private JButton JButtonDelete;
    private JButton JButtonCancel;
    private JButton JButtonPay;
    private JTable JTableCaddy;
    private JLabel JLabelCaddy;
    private JTextField JTextFieldVisaNumber;
    private JTextField JTextFieldVisaName;
    private JLabel JLabelVisaNumber;
    private JLabel JLabelVisaName;

    public MainWindowClientAchatSecure()
    {
        JFrame frame = new JFrame("Client Achat Sécurisé - BSPPS");

        frame.setContentPane(mainPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1300, 700);
        frame.setLocationRelativeTo(null);

        JSpinnerQuantity.setModel(new SpinnerNumberModel(1, 1, 100, 1));

        JTableBooks.setModel(new DefaultTableModel(new String[]{"ID", "Titre", "ISBN", "Auteur ID", "Sujet ID", "Pages", "Prix", "Stock", "Année"}, 0));
        JTableCaddy.setModel(new DefaultTableModel(new String[]{"ID", "Livre", "Quantité", "Prix unitaire"}, 0));

        JButtonConnect.setActionCommand("LOGIN");
        JButtonSearchBooks.setActionCommand("SEARCH_BOOK");
        JButtonAdd.setActionCommand("ADD_BOOK");
        JButtonDelete.setActionCommand("DELETE_BOOK");
        JButtonCancel.setActionCommand("CANCEL_CADDY");
        JButtonPay.setActionCommand("PAY_CADDY");

        frame.setVisible(true);
    }

    public void setController(ActionListener controller)
    {
        JButtonConnect.addActionListener(controller);
        JButtonSearchBooks.addActionListener(controller);
        JButtonAdd.addActionListener(controller);
        JButtonDelete.addActionListener(controller);
        JButtonCancel.addActionListener(controller);
        JButtonPay.addActionListener(controller);
    }

    public String getLastName()
    {
        return JTextFieldLastName.getText();
    }

    public String getFirstName()
    {
        return JTextFieldFirstName.getText();
    }

    public int getClientNumber()
    {
        return Integer.parseInt(JTextFieldClientNumber.getText());
    }

    public String getTitle()
    {
        return JTextFieldTitle.getText();
    }

    public String getAuthor()
    {
        return JTextFieldAuthor.getText();
    }

    public String getSubject()
    {
        return JTextFieldSubject.getText();
    }

    public String getMaxPrice()
    {
        return JTextFieldPriceMax.getText();
    }

    public Integer getSelectedBookId()
    {
        int ligne = JTableBooks.getSelectedRow();

        if (ligne == -1)
        {
            return null;
        }

        Integer id = (Integer) JTableBooks.getValueAt(ligne, 0);

        return id;
    }

    public int getQuantity()
    {
        return (Integer) JSpinnerQuantity.getValue();
    }

    public String getSelectedBookTitle()
    {
        int ligne = JTableBooks.getSelectedRow();

        if (ligne == -1)
        {
            return null;
        }

        String titre = JTableBooks.getValueAt(ligne, 1).toString();

        return titre;
    }

    public double getSelectedBookPrice()
    {
        int ligne = JTableBooks.getSelectedRow();

        if (ligne == -1)
        {
            return 0;
        }

        double prix = ((Number) JTableBooks.getValueAt(ligne, 6)).doubleValue();

        return prix;
    }

    public Integer getSelectedCaddyBookId()
    {
        int ligne = JTableCaddy.getSelectedRow();

        if (ligne == -1)
        {
            return null;
        }

        Integer id = (Integer) JTableCaddy.getValueAt(ligne, 0);

        return id;
    }

    public int getSelectedCaddyQuantity()
    {
        int ligne = JTableCaddy.getSelectedRow();

        if (ligne == -1)
        {
            return 0;
        }

        Integer quantite = (Integer) JTableCaddy.getValueAt(ligne, 2);
        return quantite;
    }

    public String getVisaNumber()
    {
        return JTextFieldVisaNumber.getText();
    }

    public String getVisaName()
    {
        return JTextFieldVisaName.getText();
    }

    public void showMessage(String message)
    {
        JOptionPane.showMessageDialog(mainPanel, message);
    }

    public void clearCaddy()
    {
        DefaultTableModel modele = (DefaultTableModel) JTableCaddy.getModel();
        modele.setRowCount(0);
    }

    public void afficherLivres(ArrayList<Book> livres)
    {
        DefaultTableModel modele = (DefaultTableModel) JTableBooks.getModel();

        modele.setRowCount(0);


        for (Book livre : livres)
        {
            modele.addRow(new Object[]{
                    livre.getId(),
                    livre.getTitle(),
                    livre.getIsbn(),
                    livre.getIdAuthor(),
                    livre.getIdSubject(),
                    livre.getPageCount(),
                    livre.getPrice(),
                    livre.getStockQuantity(),
                    livre.getPublishYear()
            });
        }
    }

    public void addCaddy(Integer bookId, String title, int quantity, double price)
    {
        DefaultTableModel modele = (DefaultTableModel) JTableCaddy.getModel();

        for (int i = 0; i < modele.getRowCount(); i++)
        {
            if (bookId.equals(modele.getValueAt(i, 0)))
            {
                int oldQuantity = (Integer) modele.getValueAt(i, 2);
                modele.setValueAt(oldQuantity + quantity, i, 2);
                return;
            }
        }

        modele.addRow(new Object[]{bookId, title, quantity, price});
    }

    public void deleteCaddy(Integer bookId, int quantity)
    {
        DefaultTableModel modele = (DefaultTableModel) JTableCaddy.getModel();

        for (int i = 0; i < modele.getRowCount(); i++)
        {
            if (bookId.equals(modele.getValueAt(i, 0)))
            {
                int oldQuantity = (Integer) modele.getValueAt(i, 2);

                if (quantity >= oldQuantity)
                {
                    modele.removeRow(i);
                }
                else
                {
                    modele.setValueAt(oldQuantity - quantity, i, 2);
                }

                return;
            }
        }
    }

    public static void main(String[] args)
    {
        FlatDarculaLaf.setup();
        Security.addProvider(new BouncyCastleProvider());

        try
        {
            MainWindowClientAchatSecure fenetre = new MainWindowClientAchatSecure();

            ClientAchatSecureTCP client = new ClientAchatSecureTCP("127.0.0.1", 5002);

            ClientAchatSecureController controller = new ClientAchatSecureController(fenetre, client);
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }
}
