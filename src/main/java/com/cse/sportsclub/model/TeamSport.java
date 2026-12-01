package com.cse.sportsclub.model;

/** A sport played by a team, priced per player. */
public class TeamSport extends SportsActivity {

    private static final long serialVersionUID = 1L;

    private int teamSize;
    private String league;

    public TeamSport(String activityId, String name, double baseMonthlyFee, int capacity,
                     String room, Coach coach, int teamSize, String league) {
        super(activityId, name, baseMonthlyFee, capacity, room, coach);
        this.teamSize = teamSize;
        this.league = league;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) {
        this.teamSize = teamSize;
    }

    public String getLeague() {
        return league;
    }

    public void setLeague(String league) {
        this.league = league;
    }

    @Override
    public String getCategory() {
        return "Team";
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseMonthlyFee();
    }

    @Override
    public String describe() {
        return "Team of " + teamSize + " players, " + league + " league.";
    }
}
