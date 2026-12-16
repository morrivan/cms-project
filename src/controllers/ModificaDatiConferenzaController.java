package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import models.Conferenza;
import models.User;
import models.UserRuolo;
import services.ConferenzaService;
import services.UserRuoloService;
import services.UserService;
import utils.SceneManager;
import utils.SessionManager;

import java.time.LocalDate;
import java.util.List;

public class ModificaDatiConferenzaController {

    @FXML private DatePicker dataPicker;
    @FXML private DatePicker fineConferenzaPicker;
    @FXML private DatePicker scadenzaSubmissionPicker;
    @FXML private DatePicker scadenzaReviewPicker;
    @FXML private DatePicker scadenzaAcceptancePicker;
    @FXML private DatePicker scadenzaFinalSubmissionPicker;
    @FXML private Label feedbackLabel;
    @FXML private Button confermaButton;

    private final ConferenzaService conferenzaService = new ConferenzaService();
    private final UserRuoloService userRuoloService = new UserRuoloService();
    private final UserService userService = new UserService();
    private Conferenza conferenza;

    @FXML
    public void initialize() {
        conferenza = SessionManager.getConferenzaSelezionata();
        if (conferenza == null) {
            feedbackLabel.setText("Nessuna conferenza selezionata.");
            confermaButton.setDisable(true);
            return;
        }
        fineConferenzaPicker.setValue(conferenza.getFineConferenza());
        scadenzaSubmissionPicker.setValue(conferenza.getScadenzaSubmission());
        scadenzaReviewPicker.setValue(conferenza.getScadenzaReview());
        scadenzaAcceptancePicker.setValue(conferenza.getScadenzaAcceptance());
        scadenzaFinalSubmissionPicker.setValue(conferenza.getScadenzaFinalSubmission());
        dataPicker.setValue(conferenza.getData());
    }

    @FXML
    void handleConferma(ActionEvent event) {
        try {
            LocalDate scadenzaSubmission = scadenzaSubmissionPicker.getValue();
            LocalDate scadenzaReview = scadenzaReviewPicker.getValue();
            LocalDate scadenzaAcceptance = scadenzaAcceptancePicker.getValue();
            LocalDate scadenzaFinalSubmission = scadenzaFinalSubmissionPicker.getValue();
            LocalDate fineConferenza = fineConferenzaPicker.getValue();
            LocalDate dataConferenza = dataPicker.getValue();

            // CONTROLLO ORDINE DATE
            if (!(scadenzaSubmission.isBefore(scadenzaReview) &&
                  scadenzaReview.isBefore(scadenzaAcceptance) &&
                  scadenzaAcceptance.isBefore(scadenzaFinalSubmission) &&
                  scadenzaFinalSubmission.isBefore(fineConferenza) &&
                  fineConferenza.isBefore(dataConferenza))) {
                feedbackLabel.setText(
                    "Le date devono essere nell'ordine corretto" 
                    
                );
                feedbackLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            conferenza.setFineConferenza(fineConferenza);
            conferenza.setScadenzaSubmission(scadenzaSubmission);
            conferenza.setScadenzaReview(scadenzaReview);
            conferenza.setScadenzaAcceptance(scadenzaAcceptance);
            conferenza.setScadenzaFinalSubmission(scadenzaFinalSubmission);
            

            boolean ok = conferenzaService.aggiornaConferenza(conferenza);
            if (ok) {
                feedbackLabel.setText("Date aggiornate con successo! Verrà inviata una mail ai partecipanti.");
                feedbackLabel.setStyle("-fx-text-fill: green;");

                // INVIO MAIL AI PARTECIPANTI (mock)
                List<UserRuolo> partecipanti = userRuoloService.getRuoliConferenza(conferenza.getId());
                for (UserRuolo ur : partecipanti) {
                    User user = userService.getUserById(ur.getUserId());
                    if (user != null) {
                        System.out.println("Invio mail a: " + user.getEmail() + " - Oggetto: Modifica date conferenza");
                    }
                }
            } else {
                feedbackLabel.setText("Errore nel salvataggio.");
                feedbackLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (Exception e) {
            feedbackLabel.setText("Errore nei dati inseriti.");
            feedbackLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        SceneManager.switchScene("/views/datiConferenza.fxml");
    }
}