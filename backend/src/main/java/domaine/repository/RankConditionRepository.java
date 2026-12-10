package domaine.repository;

import java.util.List;
import java.util.Optional;

import domaine.entity.RankCondition;


public interface RankConditionRepository {
    public default List<RankCondition> getRankCondition(){
        throw new Error("Function not implemented getRankCondition");
    }

    public default Optional<RankCondition> getRankConditionByRank(String rank){
        throw new Error("Function not implemented getRankConditionByRank");
    }

}
