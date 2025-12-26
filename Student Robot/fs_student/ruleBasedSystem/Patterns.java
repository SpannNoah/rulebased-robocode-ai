package fs_student.ruleBasedSystem;

public final class Patterns {
    private Patterns()  {}

    public static Match EnemyPursuing()
    {
        Match.DataGroupMatch enemy = new Match.DataGroupMatch();
        enemy.identifier = "EnemyTank";
        enemy.children.add(new Match.DatumMatch("Pursuing", null, null));
        return enemy;
    }

    public static Match HasFoundEnemy()
    {
        Match.DataGroupMatch self = new Match.DataGroupMatch();
        self.identifier = "MyTank";
        self.children.add(new Match.DatumMatch("HasFoundEnemy", null, null));
        return self;
    }

    public static Match FinishedMove()
    {
        Match.DataGroupMatch self = new Match.DataGroupMatch();
        self.identifier = "MyTank";
        self.children.add(new Match.DatumMatch("FinishedMove", null, null));
        return self;
    }

    public static Match FinishedTurn()
    {
        Match.DataGroupMatch self = new Match.DataGroupMatch();
        self.identifier = "MyTank";
        self.children.add(new Match.DatumMatch("FinishedTurn", null, null));
        return self;
    }

    public static Match ApproachingWall()
    {
        Match.DataGroupMatch self = new Match.DataGroupMatch();
        self.identifier = "MyTank";
        self.children.add(new Match.DatumMatch("ApproachingWall", null, null));
        return self;
    };

    public static Match.NotMatch NOEnemyFound = new Match.NotMatch(HasFoundEnemy());

    public static Match.ANDMatch CloseToWallAndFinishedTurn()
    {
        return new Match.ANDMatch(ApproachingWall(), FinishedTurn());
    }

    public static Match.ANDMatch FoundEnemyAndMoveFinished()
    {
        return new Match.ANDMatch(FinishedMove(), HasFoundEnemy());
    }


}
