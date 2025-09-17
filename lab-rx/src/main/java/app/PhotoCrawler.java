package app;

import model.Photo;
import model.PhotoSize;
import util.PhotoDownloader;
import util.PhotoProcessor;
import util.PhotoSerializer;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.core.Observable;

public class PhotoCrawler {

    private static final Logger log = Logger.getLogger(PhotoCrawler.class.getName());

    private final PhotoDownloader photoDownloader;

    private final PhotoSerializer photoSerializer;

    private final PhotoProcessor photoProcessor;

    public PhotoCrawler() throws IOException {
        this.photoDownloader = new PhotoDownloader();
        this.photoSerializer = new PhotoSerializer("./photos");
        this.photoProcessor = new PhotoProcessor();
    }

    public void resetLibrary() throws IOException {
        photoSerializer.deleteLibraryContents();
    }

    public void downloadPhotoExamples() {
//        try {
//            List<Photo> downloadedExamples = photoDownloader.getPhotoExamples();
//            for (Photo photo : downloadedExamples) {
//                photoSerializer.savePhoto(photo);
//            }
//        } catch (IOException e) {
//            log.log(Level.SEVERE, "Downloading photo examples error", e);
//        }
        photoDownloader.getPhotoExamples().subscribe(photoSerializer::savePhoto);
    }

    public void downloadPhotosForQuery(String query) throws IOException {
        // TODO Implement me :(
//        photoDownloader.searchForPhotos(query).subscribe(photoSerializer::savePhoto,
//                e -> log.log(Level.WARNING, "Could not download a photo", e)
//        );
        downloadProcessAndSavePhotos(photoDownloader.searchForPhotos(query));
    }

    public void downloadPhotosForMultipleQueries(List<String> queries) {
        // TODO Implement me :(
//        photoDownloader.searchForPhotos(queries).subscribe(photoSerializer::savePhoto,
//                e -> log.log(Level.WARNING, "Could not download a photo", e)
//        );
        downloadProcessAndSavePhotos(photoDownloader.searchForPhotos(queries));
    }

    private void downloadProcessAndSavePhotos(Observable<Photo> photoObservable){
        photoObservable.compose(this::processPhotos)
                .subscribe(photoSerializer::savePhoto,
                        e -> log.log(Level.WARNING, "Could not download a photo", e)
                );
    }

    private Observable<Photo> processPhotos(Observable<Photo> photoObservable) {
        return photoObservable
                .filter(photoProcessor::isPhotoValid)
                .groupBy(PhotoSize::resolve)
                .flatMap(
                        group -> group.getKey() == PhotoSize.LARGE ?
                                group
                                    .observeOn(Schedulers.computation())
                                    .map(photoProcessor::convertToMiniature) :
                                group
                                    .buffer(5, TimeUnit.SECONDS)
                                    .flatMapIterable(o -> o));
    }
}
