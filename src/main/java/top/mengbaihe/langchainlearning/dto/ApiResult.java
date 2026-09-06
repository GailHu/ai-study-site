package top.mengbaihe.langchainlearning.dto;

public record ApiResult(boolean ok, String message) {

    public static ApiResult success() {
        return new ApiResult(true, null);
    }

    public static ApiResult success(String message) {
        return new ApiResult(true, message);
    }

    public static ApiResult failure(String message) {
        return new ApiResult(false, message);
    }
}
