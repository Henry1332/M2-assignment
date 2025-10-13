package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedFetcher.BreedNotFoundException {
        if (breed == null || breed.isBlank()){
            throw new BreedFetcher.BreedNotFoundException("Breed is null or blank");
        }
        final OkHttpClient client = new OkHttpClient().newBuilder().build();
        final String url = "https://dog.ceo/api/breed/"
                + java.net.URLEncoder.encode(breed, java.nio.charset.StandardCharsets.UTF_8)
                + "/list";
        final Request request = new Request.Builder()
                .url(url).method("GET",null).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) {
                throw new BreedFetcher.BreedNotFoundException("Breed API is null");
            }
            final String body = response.body().string();
            final JSONObject json = new JSONObject(body);
            final String status  = json.optString("status","");
            if (!"success".equalsIgnoreCase(status)) {
                final String apiMsg = json.optString("message", "Breed not found: " + breed);
                throw new BreedFetcher.BreedNotFoundException(apiMsg);
            }
            final JSONArray arr = json.getJSONArray("message");
            final List<String> result = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                result.add(arr.getString(i));
            }
            return result;

        } catch (IOException | org.json.JSONException e) {
            throw new BreedFetcher.BreedNotFoundException("Can not find breeds for: " + breed, e);
        }

    }
}