import javafx.application.Application;
//import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
//import javafx.scene.image.Image;
//import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Minesweeper extends Application {
	private int größe = 15;
	private int buttonGröße = 40;
	private int größeFeld = größe*41;
	private int größeFeld2 = größeFeld + 30;
	private int bomben = 40;
	private TextField textFeldBomben = new TextField(""+bomben);
	private TextField textFeldGröße = new TextField(""+größe);
	private Button[][] buttons = new Button[größe][größe];
	private Button reset = new Button("Reset");
	private Label nachricht = new Label("Klicken um zu beginnen");
	private EventHandler<MouseEvent> buttonHandler;
	private EventHandler<MouseEvent> resetHandler;
	private int flaggen = bomben;
	private Label nachricht2 = new Label("Anzahl der Flaggen: "+flaggen);
//	private Label größeLabel = new Label("Feldgröße: ");
	private int[][] spielfeldWerte;
	private boolean ersterKlick = true;
	private String bombenZeichen = "B";
	private String safeZeichen = "S";
	HBox nachrichtBomben = new HBox();


	//	Icons für Flagge einblenden(fand ich nicht so schön und habs rausgelassen)
	//	private Image flaggeZeichen = new Image(getClass().getResourceAsStream("/icons/Minesweeper_flag.svg.png"));
	//	private ImageView flaggenView = new ImageView(flaggeZeichen);

	public void start(Stage stage) throws Exception {
		//		flaggenView.setFitWidth(buttonGröße);
		//		flaggenView.setFitHeight(buttonGröße);
		//		flaggenView.setPreserveRatio(true);

		buttonHandler = new EventHandler<MouseEvent>() {
			public void handle(MouseEvent event) {
				Button button = (Button) event.getSource();
				if (event.getButton() == MouseButton.PRIMARY) {
					//linksklick
					// Suche nach der Position des geklickten Buttons im Array
					if(!button.getText().equals(safeZeichen)) {
						for (int r = 0; r < größe; r++) {
							for (int c = 0; c < größe; c++) {
								if (buttons[r][c] == button) {
									// Der Button wurde gefunden, Position (r, c) übergeben
									buttonGeklickt(r, c);
									if(gewonnen()) {
										spielfeldAufdecken();
										disableButton();
										nachricht.setText("Du hast gewonnen! :^)");
										nachricht2.setText("");
									}
									return; // Schleife abbrechen, da Button gefunden
								}
							}
						}
					}
				} else if (event.getButton() == MouseButton.SECONDARY) {
					//rechtsklick
					if(button.getText().equals("")) {
						if(flaggen > 0) {
							//if (button.getGraphic() == null && flaggen > 0) {
							//button.setGraphic(flaggenView);
							button.setText(safeZeichen);
							button.setStyle("-fx-text-fill: purple; -fx-background-color: yellow");
							flaggen--;
						}
					} else if(button.getText().equals(safeZeichen)) {
						//else if (button.getGraphic() != null) {
						button.setText("");
						button.setStyle("");
						flaggen++;
					}
					nachricht2.setText("Anzahl der Flaggen: "+ flaggen);
				}
			}
		};
		resetHandler = new EventHandler<MouseEvent>() {
			public void handle(MouseEvent event) {
//				nachricht.setText("Test");
			//	größe = Integer.valueOf(textFeldGröße.getText());
				bomben = Integer.valueOf(textFeldBomben.getText());
				deckeFeldZu();
				flaggen = bomben;
				nachricht2.setText("Anzahl der Flaggen: "+ flaggen);
				enableButton();
				ersterKlick = true;
			}
		};
		GridPane grid = new GridPane();
		grid.setAlignment(Pos.CENTER);
		grid.setPadding(new Insets(10));
		for(int r = 0; r < größe; r++) {
			for(int c = 0; c < größe; c++) {
				buttons[r][c] = new Button();
				buttons[r][c].setMinSize(buttonGröße, buttonGröße);
				buttons[r][c].setFont(new Font((buttonGröße/2 - 6)));
				buttons[r][c].setOnMouseClicked(buttonHandler);
				grid.add(buttons[r][c],c,r);
			}
		}
		nachricht.setText("Anzahl der Bomben: ");
		nachrichtBomben.getChildren().addAll(nachricht, textFeldBomben);
		textFeldGröße.setMaxWidth(35);
		textFeldBomben.setMaxWidth(35);
		HBox nachrichten = new HBox(10);
		nachrichten.getChildren().addAll(nachrichtBomben,nachricht2,reset);
		//größeLabel,textFeldGröße,
		
		reset.setOnMouseClicked(resetHandler);

		VBox main = new VBox();
		main.getChildren().addAll(grid, nachrichten);

		Scene scene = new Scene(main, größeFeld, größeFeld2);
		stage.setScene(scene);
		stage.setTitle("Minesweeper");
		stage.show();
	}
	private void disableButton() {
		for(int r = 0; r < größe; r++) {
			for(int c = 0; c < größe; c++ ){
				buttons[r][c].setDisable(true);
			}
		}
	}
	private void enableButton() {
		for(int r = 0; r < größe; r++) {
			for(int c = 0; c < größe; c++ ){
				buttons[r][c].setDisable(false);
			}
		}
		
	}
	private void spielfeldAufdecken() {
		for(int r = 0; r < größe; r++) {
			for(int c = 0; c < größe; c++ ){
				if(buttons[r][c].getText().equals(safeZeichen) && spielfeldWerte[r][c] == -1) {
					buttons[r][c].setStyle("-fx-text-fill: white ; -fx-background-color: green");
				} else if (buttons[r][c].getText().equals(safeZeichen) && !(spielfeldWerte[r][c] == -1)) {
					buttons[r][c].setStyle("-fx-text-fill: white ; -fx-background-color: #FF0000");
				} else {
					if(spielfeldWerte[r][c] == -1) {
						buttons[r][c].setText(spielfeldWerte[r][c]+"");
						if(buttons[r][c].getText().equals("-1")) {
							buttons[r][c].setText(bombenZeichen);
							if(!gewonnen()) {
								buttons[r][c].setStyle("-fx-text-fill: white ; -fx-background-color: #FF0000");
							} else {
								buttons[r][c].setStyle("-fx-text-fill: white ; -fx-background-color: green");
							}
						}
					}
				}
				disableButton();
			}
		}	
	}
	// Initialisiere die Felder und speichere die Bomben- und Zahlenwerte
	private void initialisiereSpielfeld(int startR, int startC) {
		spielfeldWerte = new int[größe][größe];

		//bomben setzen
		if (bomben < (größe*größe - 8)) {
			for (int i = 0; i < bomben; ) {
				int r = (int) (Math.random() * größe);
				int c = (int) (Math.random() * größe);

				// Stelle sicher, dass keine Bombe in (startR, startC) oder um (startR, startC) platziert wird
				if ((r >= startR - 1 && r <= startR + 1) && (c >= startC - 1 && c <= startC + 1)) {
					continue; // Keine Bombe im Startbereich setzen
				}

				// Platziere Bombe nur, wenn an dieser Stelle noch keine ist
				if (spielfeldWerte[r][c] != -1) {
					spielfeldWerte[r][c] = -1;
					i++;
				}
			}
//			nachricht.setText("Anzahl der Bomben: ");
//			nachrichtBomben.getChildren().addAll(nachricht, textFeldBomben);
		} else {
			nachricht.setText("Zu viele Bomben du Hs :)");
			disableButton();
		}

		for(int r = 0; r < größe; r++) {
			for(int c = 0; c < größe; c++) {
				if(spielfeldWerte[r][c] != -1) { // Wenn keine Bombe, berechne Anzahl umliegender Bomben
					spielfeldWerte[r][c] = berechneUmliegendeBomben(r, c);
				}
			}
		}
	}
	// Berechne, wie viele Bomben um eine Zelle sind
	private int berechneUmliegendeBomben(int r, int c) {
		int wievieleB = 0;

		for(int i = -1; i <= 1; i++) {
			for(int j = -1; j <= 1; j++) {
				if(i == 0 && j == 0) continue; // Die Zelle selbst nicht prüfen
				int nachbarRow = r + i;
				int nachbarCol = c + j;

				// Stelle sicher, dass die Nachbarzelle innerhalb der Grenzen liegt
				if(nachbarRow >= 0 && nachbarRow < größe && nachbarCol >= 0 && nachbarCol < größe) {
					if(spielfeldWerte[nachbarRow][nachbarCol] == -1) { // Wenn Nachbar eine Bombe ist
						wievieleB++;
					}
				}
			}
		}
		return wievieleB;
	}

	// Beim Klick auf einen Button wird das entsprechende Feld aufgedeckt
	private void buttonGeklickt(int r, int c) {
		if(ersterKlick) {
			initialisiereSpielfeld(r, c);
			ersterKlick = false;
		}

		if(spielfeldWerte[r][c] == -1) {
			// Wenn Bombe aufgedeckt wurde
			spielfeldAufdecken(); 
			disableButton();
			nachricht.setText("Du hast verloren o7");

		} else if (spielfeldWerte[r][c] == 0) {
			// Wenn eine 0 aufgedeckt wurde, führe die rekursive Methode aus
			deckeFelderAuf(r, c);
		} else {
			buttons[r][c].setText(spielfeldWerte[r][c] + "");
			buttons[r][c].setStyle("-fx-background-color: white");
		}
	}
	private void deckeFelderAuf(int r, int c) {
		// Wenn das Feld außerhalb des Spielfelds liegt oder schon aufgedeckt ist, brich ab, oder wenn es als safe makiert wurde
		if (r < 0 || r >= größe || c < 0 || c >= größe || buttons[r][c].getText().equals(" ") || buttons[r][c].getText().equals(safeZeichen)) {
			return;
		}
		// Zeige die Zahl an
		buttons[r][c].setText(spielfeldWerte[r][c] == 0 ? " " : spielfeldWerte[r][c] + "");
		buttons[r][c].setStyle("-fx-background-color: white");

		// Wenn das Feld keine 0 ist, brich die Rekursion ab
		if (spielfeldWerte[r][c] != 0) {
			return;
		}
		// Rekursiv die benachbarten Felder aufdecken
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				if (i == 0 && j == 0) {
					continue;  // Das aktuelle Feld selbst überspringen
				}
				deckeFelderAuf(r + i, c + j);  // Benachbarte Felder überprüfen
			}
		}
	}

	private boolean gewonnen() {
		// erster Versuch (richtig hässlich hat aber bis zu nem bestimmten grad funktioniert)
		//		int i = 0;
		//		int b = 0;
		//		for(int r = 0; r < größe; r++) {
		//			for(int c = 0; c < größe; c++) {
		//				if(spielfeldWerte[r][c] == 0) b++;
		//				if(buttons[r][c].getText().equals(String.valueOf(spielfeldWerte[r][c]))) {
		//					i++;
		//					if(i == (größe*größe-bomben-b)) {
		//						return true;
		//					}
		//				}
		//			}
		//		}
		//		return false;

		//Zweiter versuch (funktioniert glaube ich)
		//		for (int r = 0; r < größe; r++) {
		//			for (int c = 0; c < größe; c++) {
		//				if (spielfeldWerte[r][c] == -1 && !buttons[r][c].getText().equals(safeZeichen)) {
		//					return false;
		//				}
		//				if (spielfeldWerte[r][c] != -1) {
		//					String expectedValue = spielfeldWerte[r][c] == 0 ? " " : String.valueOf(spielfeldWerte[r][c]);
		//					if (!buttons[r][c].getText().equals(expectedValue)) {
		//						return false;
		//					}
		//				}
		//			}
		//		}
		//		return true; 

		//Dritter Versuch (Besser muss es nicht sein)
		for (int r = 0; r < größe; r++) {
			for (int c = 0; c < größe; c++) {
				// Überprüfe, ob ein nicht-Bomben-Feld noch verdeckt ist
				if (spielfeldWerte[r][c] != -1 && buttons[r][c].getText().equals("")) {
					return false;
				}
			}
		}
		return true; // Alle nicht-Bomben-Felder sind aufgedeckt, der Spieler hat gewonnen
	}
	public void deckeFeldZu() {
		for (int r = 0; r < größe; r++) {
			for (int c = 0; c < größe; c++) {
				if(spielfeldWerte != null) spielfeldWerte[r][c] = 0;
				buttons[r][c].setText("");
				buttons[r][c].setStyle("");
			}
		}
	}
}
