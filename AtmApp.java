package ATM;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

public class AtmApp extends Application {

    private String currentAccount;
    private String holderName;

    @Override
    public void start(Stage stage) {
        showLogin(stage);
    }

    private void showLogin(Stage stage) {

        Label title = new Label("TransactX ATM");

        TextField accField = new TextField();
        accField.setPromptText("Enter Account Number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter PIN");

        Label msg = new Label();

        Button loginBtn = new Button("Login");

        loginBtn.setOnAction(e -> {

            String acc = accField.getText().trim();
            String pin = pinField.getText().trim();

            if (acc.isEmpty() || pin.isEmpty()) {
                msg.setText("Fill all fields");
                return;
            }

            if (!AtmService.authenticate(acc, pin)) {
                msg.setText("Invalid Account or PIN");
                return;
            }

            currentAccount = acc;
            holderName = AtmService.getHolderName(acc);

            String otp = OtpService.generateOtp();

            System.out.println("================================");
            System.out.println("Generated OTP: " + otp);
            System.out.println("================================");

            showOtpScreen(stage);
        });

        VBox root = new VBox(15, title, accField, pinField, loginBtn, msg);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        stage.setScene(new Scene(root, 400, 400));
        stage.setTitle("ATM Login");
        stage.show();
    }

    private void showOtpScreen(Stage stage) {

        Label title = new Label("OTP Verification");

        TextField otpField = new TextField();
        otpField.setPromptText("Enter OTP");

        Label timerLabel = new Label("OTP expires in 5:00");

        Label msg = new Label();

        Button verifyBtn = new Button("Verify OTP");

        final int[] secs = {300};

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {

            secs[0]--;

            int min = secs[0] / 60;
            int sec = secs[0] % 60;

            timerLabel.setText("OTP expires in: " + min + ":" + String.format("%02d", sec));

            if (secs[0] <= 0) {
                timerLabel.setText("OTP Expired");
                verifyBtn.setDisable(true);
            }

        }));

        timeline.setCycleCount(300);
        timeline.play();

        verifyBtn.setOnAction(e -> {

            String enteredOtp = otpField.getText().trim();

            String result = OtpService.verifyOtp(enteredOtp);

            switch (result) {

                case "SUCCESS":
                    timeline.stop();
                    showDashboard(stage);
                    break;

                case "EXPIRED":
                    msg.setText("OTP Expired");
                    break;

                case "INVALID":
                    msg.setText("Invalid OTP");
                    break;

                default:
                    msg.setText("No OTP Generated");
            }
        });

        VBox root = new VBox(15, title, otpField, timerLabel, verifyBtn, msg);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        stage.setScene(new Scene(root, 400, 400));
    }

    private void showDashboard(Stage stage) {

        Label welcome = new Label("Welcome " + holderName);

        Label balanceLabel = new Label(
                "Balance: ₹" + AtmService.getBalance(currentAccount)
        );

        TextField amountField = new TextField();
        amountField.setPromptText("Enter Amount");

        TextField receiverField = new TextField();
        receiverField.setPromptText("Receiver Account");

        Label msg = new Label();

        Button depositBtn = new Button("Deposit");
        Button withdrawBtn = new Button("Withdraw");
        Button transferBtn = new Button("Transfer");
        Button historyBtn = new Button("History");
        Button refreshBtn = new Button("Refresh");
        Button logoutBtn = new Button("Logout");

        depositBtn.setOnAction(e -> {

            try {

                double amount = Double.parseDouble(amountField.getText());

                if (AtmService.deposit(currentAccount, amount)) {
                    msg.setText("Deposit Successful");
                    balanceLabel.setText(
                            "Balance: ₹" + AtmService.getBalance(currentAccount)
                    );
                }

            } catch (Exception ex) {
                msg.setText("Invalid Amount");
            }
        });

        withdrawBtn.setOnAction(e -> {

            try {

                double amount = Double.parseDouble(amountField.getText());

                String result = AtmService.withdraw(currentAccount, amount);

                msg.setText(result);

                balanceLabel.setText(
                        "Balance: ₹" + AtmService.getBalance(currentAccount)
                );

            } catch (Exception ex) {
                msg.setText("Invalid Amount");
            }
        });

        transferBtn.setOnAction(e -> {

            try {

                String toAcc = receiverField.getText();

                double amount = Double.parseDouble(amountField.getText());

                String result = AtmService.transfer(currentAccount, toAcc, amount);

                msg.setText(result);

                balanceLabel.setText(
                        "Balance: ₹" + AtmService.getBalance(currentAccount)
                );

            } catch (Exception ex) {
                msg.setText("Transfer Failed");
            }
        });

        historyBtn.setOnAction(e -> {

            List<String[]> history = AtmService.getHistory(currentAccount);

            System.out.println("========== HISTORY ==========");

            for (String[] txn : history) {

                System.out.println(
                        txn[0] + " | ₹" +
                        txn[1] + " | " +
                        txn[2] + " | " +
                        txn[3]
                );
            }

            System.out.println("=============================");
        });

        refreshBtn.setOnAction(e -> {
            balanceLabel.setText(
                    "Balance: ₹" + AtmService.getBalance(currentAccount)
            );
        });

        logoutBtn.setOnAction(e -> {
            OtpService.clearOtp();
            showLogin(stage);
        });

        VBox root = new VBox(
                12,
                welcome,
                balanceLabel,
                amountField,
                receiverField,
                depositBtn,
                withdrawBtn,
                transferBtn,
                historyBtn,
                refreshBtn,
                logoutBtn,
                msg
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        stage.setScene(new Scene(root, 450, 600));
    }

    public static void main(String[] args) {
        launch();
    }
}