package org.datamodel;

import java.util.ArrayList;
import java.util.List;

public class ComplexTask extends Task{
    private static final long serialVersionUID = 1L;
    List<Task> lista = new ArrayList<>();


    public ComplexTask(int idTask, String statusTask) {
        super(idTask, statusTask);
    }


    @Override
    public int estimateDuration() {
        int s=0;
        for(Task k : lista)
        {
            s=s+k.estimateDuration();
        }
        return s;
    }

    public void addTask(Task t)
    {
        lista.add(t);
    }
    public void deleteTask(Task t)
    {
        if(lista.isEmpty()==false)
            lista.remove(t);
    }
    public List<Task> getSubTask()
    {
        return new ArrayList<>(lista);
    }
}
