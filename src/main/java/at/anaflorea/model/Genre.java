package at.anaflorea.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Genre {
    ACTION, ADVENTURE, COMEDY, DRAMA, HORROR, @JsonProperty("sci-fi") SCI_FI, THRILLER, RPG, SHOOTER, STRATEGY, PUZZLE
}
