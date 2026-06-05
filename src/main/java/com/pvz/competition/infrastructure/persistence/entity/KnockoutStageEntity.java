package com.pvz.competition.infrastructure.persistence.entity;

import com.pvz.competition.domain.model.enums.MatchFormat;
import jakarta.persistence.*;

@Entity
@Table(name = "knockout_stages")
@DiscriminatorValue("KNOCKOUT")
public class KnockoutStageEntity extends CompetitionStageEntity {

    @Column(name = "round_names", columnDefinition = "jsonb")
    private String roundNames;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_format", length = 10)
    private MatchFormat matchFormat = MatchFormat.BO1;

    @OneToOne(mappedBy = "knockoutStage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private BracketTreeEntity bracket;

    public String getRoundNames() { return roundNames; }
    public void setRoundNames(String roundNames) { this.roundNames = roundNames; }
    public MatchFormat getMatchFormat() { return matchFormat; }
    public void setMatchFormat(MatchFormat matchFormat) { this.matchFormat = matchFormat; }
    public BracketTreeEntity getBracket() { return bracket; }
    public void setBracket(BracketTreeEntity bracket) { this.bracket = bracket; }
}
