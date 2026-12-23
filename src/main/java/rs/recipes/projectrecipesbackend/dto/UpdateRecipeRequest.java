package rs.recipes.projectrecipesbackend.dto;

import java.util.List;

public class UpdateRecipeRequest extends CreateRecipeRequest {

    private List<Long> removeImageIds;
    private boolean removeVideo;

    public UpdateRecipeRequest() {
    }

    public List<Long> getRemoveImageIds() {
        return removeImageIds;
    }

    public void setRemoveImageIds(List<Long> removeImageIds) {
        this.removeImageIds = removeImageIds;
    }

    public boolean isRemoveVideo() {
        return removeVideo;
    }

    public void setRemoveVideo(boolean removeVideo) {
        this.removeVideo = removeVideo;
    }
}