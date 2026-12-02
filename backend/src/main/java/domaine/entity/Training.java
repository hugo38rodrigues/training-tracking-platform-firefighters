package domaine.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Training {
    private String name;
    private int trainingNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Skill> skillsNeeded = new ArrayList<Skill>();
    private List<Skill> skillDelivered = new ArrayList<Skill>();
    private boolean hasDifferentiation;

    public Training(String name, int trainingNumber, LocalDate startDate, LocalDate endDate, List<Skill> skillsNeeded,
            List<Skill> skillDelivered, boolean hasDifferentiation) {
        this.name = name;
        this.trainingNumber = trainingNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.skillsNeeded = skillsNeeded;
        this.skillDelivered = skillDelivered;
        this.hasDifferentiation = hasDifferentiation;
    }

    public int getTrainingNumber() {
        return trainingNumber;
    }

    public void setTrainingNumber(int trainingNumber) {
        this.trainingNumber = trainingNumber;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getName() {
        return name;
    }

    public List<Skill> getSkillDelivered() {
        return skillDelivered;
    }

    public void setSkillDelivered(List<Skill> skillDelivered) {
        this.skillDelivered = skillDelivered;
    }

    public List<Skill> getSkillsNeeded() {
        return skillsNeeded;
    }

    public void setSkillsNeeded(List<Skill> skillsNeeded) {
        this.skillsNeeded = skillsNeeded;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public boolean hasDifferentiation() {
        return hasDifferentiation;
    }

    @Override
    public String toString() {
        return "Training [name=" + name + ", formationNumber=" + trainingNumber + ", startDate=" + startDate
                + ", endDate=" + endDate + ", skillsNeeded=" + skillsNeeded + ", skillDelivered=" + skillDelivered
                + ", hasDifferentiation=" + hasDifferentiation + "]";
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + trainingNumber;
        result = prime * result + ((startDate == null) ? 0 : startDate.hashCode());
        result = prime * result + ((endDate == null) ? 0 : endDate.hashCode());
        result = prime * result + ((skillsNeeded == null) ? 0 : skillsNeeded.hashCode());
        result = prime * result + ((skillDelivered == null) ? 0 : skillDelivered.hashCode());
        result = prime * result + (hasDifferentiation ? 1231 : 1237);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Training other = (Training) obj;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        if (trainingNumber != other.trainingNumber)
            return false;
        if (startDate == null) {
            if (other.startDate != null)
                return false;
        } else if (!startDate.equals(other.startDate))
            return false;
        if (endDate == null) {
            if (other.endDate != null)
                return false;
        } else if (!endDate.equals(other.endDate))
            return false;
        if (skillsNeeded == null) {
            if (other.skillsNeeded != null)
                return false;
        } else if (!skillsNeeded.equals(other.skillsNeeded))
            return false;
        if (skillDelivered == null) {
            if (other.skillDelivered != null)
                return false;
        } else if (!skillDelivered.equals(other.skillDelivered))
            return false;
        if (hasDifferentiation != other.hasDifferentiation)
            return false;
        return true;
    }

}
