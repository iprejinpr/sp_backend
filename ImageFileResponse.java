package com.challenge.mediaHandlerApi.solution;

public class ImageFileResponse {
    private int id;
    private String filename;
    private String contentType;
    private String path;
    private int userId;

    public ImageFileResponse() {}

    public ImageFileResponse(int id, String filename, String contentType, String path, int userId) {
        this.id = id;
        this.filename = filename;
        this.contentType = contentType;
        this.path = path;
        this.userId = userId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}