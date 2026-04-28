package thumbnail_downloader;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

import java.io.InputStream;
import java.net.URL;
import java.util.regex.*;

@Controller
public class ThumbnailController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/thumbnail")
    public String getThumbnail(
            @RequestParam String url,
            Model model) {

        String videoId = extractId(url);

        if (videoId == null) {
            model.addAttribute(
                    "error",
                    "Invalid YouTube URL");
            return "index";
        }

        model.addAttribute("videoId", videoId);

        model.addAttribute(
                "maxThumb",
                "https://img.youtube.com/vi/"
                        + videoId +
                        "/maxresdefault.jpg");

        model.addAttribute(
                "hqThumb",
                "https://img.youtube.com/vi/"
                        + videoId +
                        "/hqdefault.jpg");

        model.addAttribute(
                "defaultThumb",
                "https://img.youtube.com/vi/"
                        + videoId +
                        "/default.jpg");

        return "index";
    }

    @GetMapping("/download/{id}/{quality}")
    @ResponseBody
    public ResponseEntity<byte[]> download(
            @PathVariable String id,
            @PathVariable String quality) throws Exception {

        String fileName;

        switch (quality) {

            case "max":
                fileName = "maxresdefault.jpg";
                break;

            case "hq":
                fileName = "hqdefault.jpg";
                break;

            default:
                fileName = "default.jpg";
        }

        String imageUrl = "https://img.youtube.com/vi/"
                + id +
                "/"
                + fileName;

        InputStream in = new URL(imageUrl).openStream();

        byte[] bytes = in.readAllBytes();

        HttpHeaders headers = new HttpHeaders();

        headers.setContentDisposition(
                ContentDisposition
                        .attachment()
                        .filename(
                                "youtube-thumbnail.jpg")
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(
                        MediaType.IMAGE_JPEG)
                .body(bytes);

    }

    private String extractId(String url) {

        Pattern p = Pattern.compile(
                "(?:v=|youtu\\.be/)([\\w-]{11})");

        Matcher m = p.matcher(url);

        if (m.find()) {
            return m.group(1);
        }

        return null;

    }

}