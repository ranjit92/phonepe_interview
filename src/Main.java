import com.phonepe.interview.CacheConfig;
import com.phonepe.interview.HPInMemoryCache;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws InterruptedException {
        HPInMemoryCache<String, String> cache = new CacheConfig()
                .maxSize(3)
                .defaultTTL(1000)
                .cleanupInterval(1000)
                .build();


        System.out.println(cache.toString());
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");
        Thread.sleep(1200);
        cache.put("key4", "value4");
        System.out.println("key1");
        System.out.println(cache.get("key1"));
    }
}