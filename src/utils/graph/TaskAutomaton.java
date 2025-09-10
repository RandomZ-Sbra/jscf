package utils.graph;

import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class TaskAutomaton<E, C, T> extends HeapAutomaton<E,C> {
    private HashMap<Integer, HashMap<Integer, Consumer<T>>> tasks = new HashMap<>(10);
    
    public TaskAutomaton() {
        super();
    }

    public TaskAutomaton(boolean labeled) {
        super(labeled);
    }

    public boolean addConnection(int fromState, int toState, Predicate<C> cond, Consumer<T> task) {
        boolean res = super.addConnection(fromState, toState, cond);
        
        if (res) {
            if (tasks.get(fromState) == null)
                tasks.put(fromState, new HashMap<>());
            tasks.get(fromState).put(toState, task);
        }
        return res;
    }

    public boolean addConnection(String fromState, String toState, Predicate<C> cond, Consumer<T> task) {
        if (!labeled())
            throw new UnsupportedOperationException("This automaton is not labeled.");
        return addConnection(indexOf(fromState), indexOf(toState), cond, task);
    }

    @Override
    public boolean tryNavigate(int toIndex, C condition) {
        int current = currentState();
        boolean res = super.tryNavigate(toIndex, condition);
        if (res && tasks.containsKey(toIndex)) {
            try {
            tasks.get(current).get(toIndex).accept(null);
            } catch (Exception e) {
                e.printStackTrace(); // for debbug purposes
                setCurrentState(current);
                return false;
            }
        }
        return res;
    }

    public Consumer<T> getTask(int fromIndex, int toIndex) {
        if (tasks.containsKey(fromIndex))
            return tasks.get(fromIndex).get(toIndex);
        return null;
    }

    public Consumer<T> setTask(int toIndex, Consumer<T> task) {
        return tasks.get(currentState()).put(toIndex, task);
    }

    public Consumer<T> setTask(int fromIndex, int toIndex, Consumer<T> task) {
        if (!tasks.containsKey(fromIndex))
            return null;
        return tasks.get(fromIndex).put(toIndex, task);

    }

    public boolean tryNavigate(int toIndex, C condition, T toDo) {
        int current = currentState();
        boolean res = super.tryNavigate(toIndex, condition);
        if (res && tasks.get(current) != null && tasks.get(current).get(toIndex) != null) {
            try {
            tasks.get(current).get(toIndex).accept(toDo);
            } catch (Exception e) {
                e.printStackTrace(); // for debbug purposes
                setCurrentState(current);
                return false;
            }
        }
        return res;
    }
}
