package DoctorAppointments.Command;

import DoctorAppointments.Domain.Identifiable;

public interface IAction<ID,T extends Identifiable<ID>> {
    void executeUndo();
    void executeRedo();
}
