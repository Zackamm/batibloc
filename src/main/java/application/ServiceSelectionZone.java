package application;

import domaine.Zone;
import domaine.VueMetier;

import java.util.List;

public class ServiceSelectionZone {

    public Zone selectionnerZoneParPoint(VueMetier vue, double x, double y) {
        if (vue == null || vue.getZones() == null || vue.getZones().isEmpty()) {
            return null;
        }

        List<Zone> zones = vue.getZones();

        for (Zone zone : zones) {
            zone.deselectionner();
        }

        Zone zoneTrouvee = null;

        for (int i = zones.size() - 1; i >= 0; i--) {
            Zone zone = zones.get(i);
            if (zone != null && zone.contient(x, y)) {
                zone.selectionner();
                zoneTrouvee = zone;
                break;
            }
        }

        return zoneTrouvee;
    }
}