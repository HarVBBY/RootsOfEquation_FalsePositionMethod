import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class algebraFPGUI {

    private JFrame frame;
    private JTextField txtEquation, txtGoalEa;
    private JTextArea txtOutput;
    private JButton btnCalculate, btnReset;
    private JLabel bgLabel;

    public algebraFPGUI() { 
        //=============== FRAME SETUP ======================
        frame = new JFrame("Solving Roots of Equations using False Position Method");
        frame.setSize(900, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);
        frame.setResizable(false);

        //====================== BACKGROUND HOLDER ============
        ImageIcon bgImage = new ImageIcon("src/calcBackground.jpg");
        bgLabel = new JLabel(bgImage);
        bgLabel.setBounds(0, 0, 900, 700);
        bgLabel.setLayout(null);
        frame.add(bgLabel);

        //============== INPUT COMPONENTS ======================
        JLabel eqBox = new JLabel("ENTER ALGEBRAIC EQUATION:");
        eqBox.setForeground(Color.WHITE);
        eqBox.setBounds(50, 30, 300, 25);
        eqBox.setFont(new Font("Times New Roman", Font.BOLD, 20));
        eqBox.setForeground(Color.BLACK);
        bgLabel.add(eqBox);



        JLabel labelEa = new JLabel("GOAL RELATIVE APPROX. ERROR (%):");
        labelEa.setForeground(Color.WHITE);
        labelEa.setBounds(50, 70, 300, 25);
        labelEa.setFont(new Font("Times New Roman", Font.BOLD, 15));
        labelEa.setForeground(Color.BLACK);
        bgLabel.add(labelEa);

        //====================Texts =======================================
        txtEquation = new JTextField();
        txtEquation.setBounds(400, 30, 400, 20);
        txtEquation.setFont(new Font("Times New Roman", Font.BOLD, 18));
        bgLabel.add(txtEquation);

        txtGoalEa = new JTextField();
        txtGoalEa.setBounds(400, 70, 150, 25);
        txtGoalEa.setFont(new Font("Times New Roman", Font.BOLD, 17));
        bgLabel.add(txtGoalEa);

        //============== BUTTONS ===================
        btnCalculate = new JButton("SOLVE");
        btnCalculate.setBounds(50, 120, 120, 25);
        btnCalculate.setFont(new Font("Times New Roman", Font.BOLD, 20));
        bgLabel.add(btnCalculate);

        btnReset = new JButton("RESTART");

        btnReset.setFont(new Font("Times New Roman", Font.BOLD, 18));
        btnReset.setBounds(730, 120, 120, 25);
        bgLabel.add(btnReset);

        //========== OUTPUT AREA =================
        txtOutput = new JTextArea();
        txtOutput.setEditable(false);
        txtOutput.setFont(new Font("Times New Roman", Font.PLAIN, 18));
        txtOutput.setForeground(Color.BLACK);
        txtOutput.setOpaque(false);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setOpaque(false);
        centerPanel.add(txtOutput);

        JScrollPane outpanel = new JScrollPane(centerPanel);
        outpanel.setBounds(50, 180, 800, 400);
        bgLabel.add(outpanel);


        //====================== BUTTON Triggerings =================
        btnCalculate.addActionListener(e -> calculateEquation());
        btnReset.addActionListener(e -> resetProgram());

        //=================SHOW FRAME ======================
        frame.setVisible(true);
    }

    //================================================================
    //LOGIC METHODS
    //================================================================

    private void calculateEquation() {
        txtOutput.setText("");
        String equation = txtEquation.getText().replaceAll("\\s+", "");
        String[] splittedEquation = equation.split("(?=[+-])");

        if (equation.isEmpty() || txtGoalEa.getText().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill out all fields.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double goalEa;
        try {
            goalEa = Double.parseDouble(txtGoalEa.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Goal Error must be a number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ArrayList<Double> results = new ArrayList<>();
        for (double x = -10; x <= 10; x++) {
            results.add(algebraicSolve(splittedEquation, x));
        }

        Double xl = null, xu = null;
        double fxl = 0, fxu = 0;

        for (int i = 0; i < results.size() - 1; i++) {
            double f1 = results.get(i);
            double f2 = results.get(i + 1);
            double x1 = -10 + i;
            double x2 = x1 + 1;

            if (f1 == 0) {
                txtOutput.append("Root found via incremental search\nRoot: " + x1 + "\n");
                return;
            } else if (f1 * f2 < 0) {
                xl = x1;
                xu = x2;
                fxl = f1;
                fxu = f2;
                break;
            }
        }

        if (xl == null || xu == null) {
            txtOutput.append("No root found within interval [-10, 10].\n");
            return;
        }

        displayInterval(xl, xu, fxl, fxu);
        runFalsePosition(splittedEquation, xl, xu, fxl, fxu, goalEa);
    }

    private void resetProgram() {
        txtEquation.setText("");
        txtGoalEa.setText("");
        txtOutput.setText("");
    }

    private void displayInterval(Double xl, Double xu, double fxl, double fxu) {
        txtOutput.append("\nInterval Found:\n");
        txtOutput.append("xl = " + xl + " , f(xl) = " + fxl + "\n");
        txtOutput.append("xu = " + xu + " , f(xu) = " + fxu + "\n\n");
    }

    private void runFalsePosition(String[] splittedEquation, double xl, double xu, double fxl, double fxu, double goalEa) {
        double Xr = 0, currentApp, fxr, fxlXr, Ea = 100, beforeApp = 0;
        boolean startEstimating = false;
        int deciPlaces = 4, iter = 1;

        String header = String.format("%-5s | %-10s | %-10s | %-10s | %-10s | %-10s | %-10s | %-12s | %-8s\n",
                "Iter", "xl", "xu", "xr", "f(xl)", "f(xu)", "f(xr)", "f(xl)*f(xr)", "Ea(%)");
        txtOutput.append(header);
        txtOutput.append("-".repeat(header.length()) + "\n");

        do {
            fxu = algebraicSolve(splittedEquation, xu);
            fxl = algebraicSolve(splittedEquation, xl);
            Xr = xu - (fxu * (xl - xu)) / (fxl - fxu);
            Xr = round(Xr, deciPlaces);

            fxr = round(algebraicSolve(splittedEquation, Xr), deciPlaces);
            fxlXr = round(fxl * fxr, deciPlaces);
            fxl = round(fxl, deciPlaces);
            fxu = round(fxu, deciPlaces);

            String EaStr;
            if (startEstimating) {
                currentApp = Xr;
                Ea = Math.abs(((currentApp - beforeApp) / currentApp) * 100);
                Ea = round(Ea, 4);
                EaStr = String.format("%.4f", Ea);
            } else {
                EaStr = "N/A";
            }

            txtOutput.append(String.format("%-5d | %-10.4f | %-10.4f | %-10.4f | %-10.4f | %-10.4f | %-10.4f | %-12.4f | %-8s\n",
                    iter, xl, xu, Xr, fxl, fxu, fxr, fxlXr, EaStr));

            if (fxlXr > 0) xl = Xr;
            else if (fxlXr < 0) xu = Xr;

            beforeApp = Xr;
            startEstimating = true;
            iter++;
        } while (Ea >= goalEa);

        txtOutput.append("-".repeat(header.length()) + "\n");
        txtOutput.append("Approximate Root: " + Xr + "\nEstimated Error: " + (startEstimating ? Ea + "%" : "N/A") + "\n");
    }

    //================================================================
    //HELPER METHODS
    //================================================================

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    private double algebraicSolve(String[] splitted, double x) {
        double result = 0.0;
        for (String term : splitted) {
            double coeff;
            double exponent;

            if (term.contains("x")) {
                int xIndex = term.indexOf("x");
                String coeffStr = term.substring(0, xIndex);

                if (coeffStr.equals("") || coeffStr.equals("+")) coeff = 1;
                else if (coeffStr.equals("-")) coeff = -1;
                else coeff = Double.parseDouble(coeffStr);

                if (term.contains("^")) {
                    int expIndex = term.indexOf("^");
                    exponent = Double.parseDouble(term.substring(expIndex + 1));
                } else {
                    exponent = 1;
                }
            } else {
                coeff = Double.parseDouble(term);
                exponent = 0;
            }

            result += coeff * Math.pow(x, exponent);
        }
        return result;
    }

    //================================================================
    //MAIN METHOD
    //================================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(algebraFPGUI::new);
    }
}
