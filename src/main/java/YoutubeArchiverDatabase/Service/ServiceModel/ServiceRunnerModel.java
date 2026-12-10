package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.Model.ServiceRunner;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiConsumer;

public class ServiceRunnerModel<T>
{
    public List<BiConsumer<ServiceRunner, T>> listeners;
    public HashMap<ServiceRunner, Instant> startTimes;
    public HashMap<ServiceRunner, BiConsumer<ServiceRunner, T>> activeListeners;

    public ServiceRunnerModel()
    {
        this.listeners = new ArrayList<>();
        this.startTimes = new HashMap<>();
        this.activeListeners = new HashMap<>();
    }

    public void AddListener(BiConsumer<ServiceRunner, T> listener)
    {
        this.listeners.add(listener);
    }
    public void RemoveListener(BiConsumer<ServiceRunner, T> listener)
    {
        this.listeners.remove(listener);
    }
}
