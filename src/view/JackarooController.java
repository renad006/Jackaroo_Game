package view;

import engine.Game;
import engine.board.Board;
import engine.board.Cell;
import engine.board.SafeZone;
import model.Colour;
import model.card.Card;
import model.player.Marble;
import model.player.Player;

import java.util.ArrayList;
import java.util.List;

public class JackarooController {
    private Game game;
    private JackarooView view;
    private static JackarooController instance = null;
    private ArrayList<Player> players;
    private ArrayList<Cell> track;
    private ArrayList<SafeZone> safeZones;
    private ArrayList<Card> firepit;

    private JackarooController() {
        players = new ArrayList<>();
        players.add(new Player("Human", Colour.RED));
        players.add(new Player("CPU 1", Colour.BLUE));
        players.add(new Player("CPU 2", Colour.YELLOW));
        players.add(new Player("CPU 3", Colour.GREEN));

        track = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            track.add(new Cell(Cell.getCellType()));
        }

        safeZones = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            safeZones.add(new SafeZone(engine.board.Cell.getMarble().getColour()));
        }

        for (Player player : players) {
            for (int j = 0; j < 4; j++) {
                Marble marble = new Marble(player.getColour());
                player.regainMarble(marble);
            }
        }

        firepit = new ArrayList<>();
    }

    public static JackarooController getInstance() {
        if (instance == null) {
            instance = new JackarooController();
        }
        return instance;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setView(JackarooView view) {
        this.view = view;
    }

    public Game getGame() {
        return game;
    }

    public void selectCard(Card card) throws Exception {
        game.selectCard(card);
    }

    public void selectMarble(Marble marble) throws Exception {
        game.selectMarble(marble);
    }

    public void editSplitDistance(int distance) throws Exception {
        game.editSplitDistance(distance);
    }

    public void handlePlayTurn() throws Exception {
        if (!game.canPlayTurn()) {
            throw new Exception("Turn skipped: No playable cards.");
        }
        game.playPlayerTurn();
        game.endPlayerTurn();
        for (Player player : players) {
            if (player.getName().startsWith("CPU") && game.getActivePlayerColour() == player.getColour()) {
                player.play();
                game.endPlayerTurn();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public void handleDrawCard() throws Exception {
        game.discardCard();
    }

    public void handleEndTurn() throws Exception {
        game.endPlayerTurn();
        for (Player player : players) {
            if (player.getName().startsWith("CPU") && game.getActivePlayerColour() == player.getColour()) {
                player.play();
                game.endPlayerTurn();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public void handleFieldMarbleShortcut() throws Exception {
        game.fieldMarble();
    }

    public void deselectAll() throws Exception {
        game.deselectAll();
        view.clearOptions();
    }

    public void terminateGame() {
        // Cleanup if needed
    }

    public ArrayList<Cell> getTrack() {
        return track;
    }

    public ArrayList<SafeZone> getSafeZones() {
        return safeZones;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public ArrayList<Card> getFirepit() {
        return firepit;
    }

    public List<Integer> getTrapCells() {
        List<Integer> trapCells = new ArrayList<>();
        ArrayList<Cell> track = Board.getTrack(); // Assuming getTrack() returns ArrayList<Cell>
        
        if (track != null) {
            for (int i = 0; i < track.size(); i++) {
                Cell cell = track.get(i);
                if (cell != null && cell.isTrap()) {
                    trapCells.add(i);
                }
            }
        }
        
        return trapCells;
    }

    public void dealInitialHands(ArrayList<Player> players) {
        view.dealInitialHands(players);
    }
}