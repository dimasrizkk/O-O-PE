package com.nangorblast.engine;

import com.nangorblast.exception.IllegalStateTransitionException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameStateManagerTest {

    @Test
    void startsInMenu() {
        assertEquals(GameState.MENU, new GameStateManager().getState());
    }

    @Test
    void followsFullPauseFlow() {
        GameStateManager states = new GameStateManager();
        states.transitionTo(GameState.PLAYING);
        states.transitionTo(GameState.PAUSED);
        states.transitionTo(GameState.PLAYING);
        states.transitionTo(GameState.LOSE);
        states.transitionTo(GameState.MENU);
        assertEquals(GameState.MENU, states.getState());
    }

    @Test
    void rejectsIllegalTransition() {
        GameStateManager states = new GameStateManager();
        IllegalStateTransitionException e =
                assertThrows(IllegalStateTransitionException.class, () -> states.transitionTo(GameState.PAUSED));
        assertEquals(GameState.MENU, e.getFrom());
        assertEquals(GameState.MENU, states.getState());
    }

    @Test
    void cannotPauseAfterGameOver() {
        GameStateManager states = new GameStateManager();
        states.transitionTo(GameState.PLAYING);
        states.transitionTo(GameState.WIN);
        assertThrows(IllegalStateTransitionException.class, () -> states.transitionTo(GameState.PAUSED));
    }

    @Test
    void notifiesListeners() {
        GameStateManager states = new GameStateManager();
        List<String> events = new ArrayList<>();
        states.addListener((from, to) -> events.add(from + "->" + to));
        states.transitionTo(GameState.PLAYING);
        assertEquals(List.of("MENU->PLAYING"), events);
    }
}
