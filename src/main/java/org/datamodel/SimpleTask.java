package org.datamodel;

public class SimpleTask extends Task{
    private static final long serialVersionUID = 1L;
    private int startHour;
    private int endHour;
    public SimpleTask(int idTask, String statusTask) {
        super(idTask, statusTask);
    }

    public SimpleTask(int idTask, String statusTask, int startHour, int endHour) {
        super(idTask, statusTask);
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    @Override
    public int estimateDuration() {
        return this.endHour-this.startHour;
    }
}
