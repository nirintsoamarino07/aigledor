package annexe;

import bean.TypeObjet;

public class Poste extends TypeObjet {

    private double qualif_min;

    public Poste() {
        super.setNomTable("poste");
    }

    public double getQualif_min() {
        return qualif_min;
    }

    public void setQualif_min(double qualif_min) {
        this.qualif_min = qualif_min;
    }

    public double getQualifmin() {
        return qualif_min;
    }

    public void setQualifmin(double qualif_min) {
        this.qualif_min = qualif_min;
    }
}
