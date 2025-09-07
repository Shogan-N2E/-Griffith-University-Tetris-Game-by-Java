package util;

import java.util.Comparator;
import logic.Score;

/**
 * Comparator for sorting Score objects in descending order of score.
 * Level is ignored for top score ranking.
 */
public class ScoreComparator implements Comparator<Score> {

    @Override
    public int compare(Score s1, Score s2) {
        // Descending order: higher score comes first
        return Integer.compare(s2.getScore(), s1.getScore());
    }

    // TODO: Optionally, implement tie-breaking rules using other config fields (playerType, initLevel, etc.)
}
