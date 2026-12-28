package com.latent.camera;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/** Host test of the roll model against a fake memory card. */
public class RollTest {
    public static void main(String[] a) throws Exception {
        File card = new File(a[0]);
        {   // A power cut at each step must leave a readable list and protect the folder.
            File spare = new File(card, "spare");
            Roll roll = Roll.create(spare, "NATURAL", 36, 0);
            for (int i = 0; i < 36; i++) roll.frames.add("frame" + i);
            roll.save();
            File list = new File(roll.dir, "ROLL.TXT"), backup = new File(roll.dir, "ROLL.BAK");
            touch(new File(roll.dir, "SAVING.TMP"), 0);
            check(Roll.open(roll.dir).frames.equals(roll.frames), "ignore a partial write");
            check(list.renameTo(backup) && roll.exists() && Roll.list(spare).get(0).frames.equals(roll.frames),
                    "recover between the two renames");
            touch(list, 0);
            check(Roll.open(roll.dir).frames.equals(roll.frames), "ignore a damaged list");
            roll.stock = "CUBANNEG";
            roll.save();
            check(Roll.open(roll.dir).stock.equals("CUBANNEG") && backup.isFile(), "prefer the new list");
            new File(roll.dir.getParentFile(), "ROLL002").mkdir();
            check(Roll.create(spare, "NATURAL", 12, 0).number == 3, "never reuse an unreadable folder");
        }
        for (boolean recovering : new boolean[] { false, true }) {
            File spare = new File(card, recovering ? "recover" : "change");
            Roll r = Roll.create(spare, "NATURAL", 12, 0);
            File photo = new File(r.dir, "01_00030.JPG"), note = new File(r.dir, "NOTES.TMP");
            touch(photo, 0);
            touch(note, 0);
            r.cleanTemp();
            List<File> none = java.util.Collections.emptyList();
            if (recovering) {
                Roll.create(spare, "NATURAL", 12, 0);
                Roll.tidy(Roll.list(spare), none);
            } else r.close(none);
            List<Roll.Shot> shots = Roll.developedAll(Roll.list(spare), null);
            check(shots.size() == 1 && shots.get(0).file.equals(photo) && note.isFile() && !Roll.open(r.dir).isOpen(),
                    "a missing frame list keeps its photo in Photos and leaves other files alone");
        }
        {   // a card from before the rename: its FILMLAB folder becomes LATENT, contents and all
            File old = new File(card, "FILMLAB/ROLL001");
            old.mkdirs();
            touch(new File(old, "ROLL.TXT"), 0);
            File home = Library.home(card);
            check(home.getName().equals("LATENT") && new File(home, "ROLL001/ROLL.TXT").exists() && !new File(card, "FILMLAB").exists(),
                    "an old FILMLAB folder is renamed to LATENT with everything in it");
            new File(home, "ROLL001/ROLL.TXT").delete();
            new File(home, "ROLL001").delete();
        }
        File dcim = new File(card, "DCIM/100MSDCF");
        dcim.mkdirs();
        new File(card, "LATENT/LUTS").mkdirs();
        touch(new File(card, "LATENT/LUTS/CUBANNEG.CUB"), 0);
        touch(new File(card, "LATENT/LUTS/PORTRA4W.CUB"), 0);
        touch(new File(card, "LATENT/LUTS/MYLOOK.CUB"), 0);
        touch(new File(card, "LATENT/LUTS/CLASSNEG.CUB"), 0);   // a film retired in v0.46.0, its look still on the card
        long t = 1700000000000L;
        for (int i = 1; i <= 3; i++) touch(new File(dcim, "DSC0100" + i + ".JPG"), t + i * 10000);   // before the roll

        List<Stock> every = Stock.all(card), stocks = Stock.offered(every);
        check(stocks.size() == 3 && stocks.get(0).id.equals("PORTRA4W") && stocks.get(1).id.equals("CUBANNEG")
                && stocks.get(2).name.equals("MYLOOK"), "stocks: built-ins in their order, then custom");
        Stock retired = Stock.byId(every, "CLASSNEG");
        check(every.size() == 4 && retired != null && retired.retired && retired.name.equals("Classic Neg 400") && retired.lut != null
                && Stock.byId(stocks, "CLASSNEG") == null, "a retired film: not offered, yet found by its id with its own name and look");
        {   // the looks on the card: an earlier Latent's are replaced by this version's, anything else stays
            String shipped = Library.firstLine(new java.io.FileInputStream("assets/luts/NATURAL.CUB"));
            boolean same = true;
            for (String n : Library.BUNDLED) same &= shipped.equals(Library.firstLine(new java.io.FileInputStream("assets/luts/" + n)));
            check(same && shipped.startsWith("# Latent look ") && !Library.stale(shipped, shipped), "the shipped looks share one first line, Latent's");
            check(Library.stale("# Latent look. Input: Sony Standard creative style JPEG (sRGB), shot neutral.", shipped)
                    && Library.stale("# Film Lab look. Input: Sony Standard creative style JPEG (sRGB).", shipped),
                    "the looks of v0.45.0 and of Film Lab are replaced");
            check(!Library.stale("TITLE \"Mine\"", shipped) && !Library.stale("# My own look", shipped) && !Library.stale(null, shipped)
                    && !Library.stale("", shipped), "your own looks, and an empty file, are left alone");
            for (String n : Library.BUNDLED) check(new File("assets/luts/" + n).exists(), n + " is in the app");
        }

        List<File> photos = Library.photos(card);
        Roll r = Roll.create(card, "CUBANNEG", 12, photos.get(0).lastModified());
        check(r.dir.getName().equals("ROLL001") && new File(r.dir, "ROLL.TXT").exists(), "roll created as ROLL001");
        check(r.exposures(Library.photos(card)).isEmpty(), "photos before loading are not on the roll");

        for (int i = 4; i <= 18; i++) touch(new File(dcim, String.format("DSC0%04d.JPG", 1000 + i)), t + i * 10000);
        List<File> exp = r.exposures(Library.photos(card));
        check(exp.size() == 12 && exp.get(0).getName().equals("DSC01004.JPG") && exp.get(11).getName().equals("DSC01015.JPG"),
                "12 exposures, oldest first, capped at the roll length: " + exp.size());

        for (File f : exp) r.frames.add(f.getPath());
        r.state = Roll.DEVELOPING;
        r.save();
        Roll back = Roll.open(r.dir);
        check(back.frames.size() == 12 && back.state.equals(Roll.DEVELOPING) && back.length == 12 && back.stock.equals("CUBANNEG"),
                "ROLL.TXT round-trips");
        check(back.output(0).getName().equals("01_01004.JPG") && back.output(11).getName().equals("12_01015.JPG"), "8.3 output names");
        check(back.developedCount() == 0, "nothing developed yet");
        touch(back.output(0), 0);
        touch(back.output(1), 0);
        touch(new File(back.dir, "03_01006.TMP"), 0);
        check(back.developedCount() == 2 && back.developed().size() == 2, "developed frames counted from files");
        back.cleanTemp();
        check(!new File(back.dir, "03_01006.TMP").exists(), "half-written .TMP removed");

        {   // an endless roll keeps each frame's film; a roll of 12 keeps its one film
            Roll e = Roll.create(card, "NATURAL", Roll.ENDLESS, 0, 1001015);
            File p16 = new File(dcim, "DSC01016.JPG"), p17 = new File(dcim, "DSC01017.JPG"), p18 = new File(dcim, "DSC01018.JPG");
            e.lookFor(p16, "CUBANNEG");
            e.lookFor(p17, "PORTRA4W");
            e.stock = "TRIX400";   // the film loaded now, for the frames with no film of their own
            e.frames.add(p16.getPath()); e.frames.add(p17.getPath()); e.frames.add(p18.getPath());
            e.save();
            Roll eb = Roll.open(e.dir);
            check(eb.stockFor(0).equals("CUBANNEG") && eb.stockFor(1).equals("PORTRA4W") && eb.stockFor(2).equals("TRIX400"),
                    "an endless roll develops each frame in the film it was shot in: " + eb.stockFor(0) + " " + eb.stockFor(1) + " " + eb.stockFor(2));
            // the viewfinder's pictures, named only once the camera is back: their films by the order they were shot
            Roll v = Roll.create(card, "NATURAL", Roll.ENDLESS, 0, 1001015);
            v.shotFilm(1001015, "CLASSNEG");
            v.shotFilm(1001015, "TRIX400");
            v.save();
            Roll vb = Roll.open(v.dir);
            check(vb.shotFilms.size() == 2 && vb.shotsAfter == 1001015, "the films of pictures not yet named round-trip");
            check(!vb.resolveShots(new java.util.ArrayList<File>()) && vb.shotFilms.size() == 2, "nothing on the card yet: kept for later");
            java.util.List<File> newestFirst = java.util.Arrays.asList(p18, p17, p16);
            Roll partial = Roll.open(v.dir);
            partial.lookFor(p17, "PORTRA4W");
            partial.collect(java.util.Collections.singletonList(p16));
            partial = Roll.open(v.dir);
            check(partial.shotFilms.size() == 1 && partial.shotsAfter == 1001016 && !partial.resolveShots(java.util.Arrays.asList(p17, p16)),
                    "a partial scan keeps the next film across restarts and skips known photos");
            partial.collect(newestFirst);
            partial = Roll.open(v.dir);
            check(partial.frames.size() == 3 && "CLASSNEG".equals(partial.stockFor(0)) && "PORTRA4W".equals(partial.stockFor(1))
                    && "TRIX400".equals(partial.stockFor(2)) && partial.shotFilms.isEmpty(),
                    "a later scan gives the remaining film to the next unnamed photo");
            check(vb.resolveShots(newestFirst) && "CLASSNEG".equals(vb.looks.get(1001016)) && "TRIX400".equals(vb.looks.get(1001017))
                    && !vb.looks.containsKey(1001018) && vb.shotFilms.isEmpty(), "named in shot order once the card shows them: " + vb.looks);
            for (File f : v.dir.listFiles()) f.delete();
            v.dir.delete();
            r.lookFor(p16, "PORTRA4W");
            check(r.looks.isEmpty() && back.stockFor(0).equals("CUBANNEG"), "a roll of 12 keeps its one film");
            for (File f : e.dir.listFiles()) f.delete();
            e.dir.delete();
        }

        Roll r2 = Roll.create(card, "PORTRA4W", 24, 0);
        List<Roll> all = Roll.list(card);
        check(all.size() == 2 && all.get(0) .number == 2 && r2.label().equals("Roll 002"), "rolls listed newest first");
        // the duplicate-frame bug: an empty roll replaced by a new one must not grab later photos
        List<File> now = Library.photos(card);
        Roll empty = Roll.create(card, "CUBANNEG", 12, now.get(0).lastModified());
        empty.close(now);
        check(!empty.exists(), "an empty roll that gets replaced is removed");
        Roll a1 = Roll.create(card, "CUBANNEG", 12, now.get(0).lastModified());
        touch(new File(dcim, "DSC01019.JPG"), t + 19 * 10000);
        touch(new File(dcim, "DSC01020.JPG"), t + 20 * 10000);
        now = Library.photos(card);
        a1.close(now);
        Roll b1 = Roll.create(card, "PORTRA4W", 12, now.get(0).lastModified());
        touch(new File(dcim, "DSC01021.JPG"), t + 21 * 10000);
        now = Library.photos(card);
        Roll a2 = Roll.open(a1.dir);
        check(a2.frames.size() == 2 && a2.exposures(now).size() == 2 && a2.until > 0, "replaced roll keeps exactly its 2 frames");
        check(b1.exposures(now).size() == 1 && b1.exposures(now).get(0).getName().equals("DSC01021.JPG"), "new roll gets only the new photo");

        // developing into the camera roll: frame 3 becomes a new photo there, its original a negative
        Roll d = Roll.open(back.dir);
        File print = new File(dcim, "DSC01022.JPG");
        touch(print, t + 22 * 10000);   // Sony's encoder names it, with a new file time
        d.setPrint(2, print);
        d.save();
        Roll d2 = Roll.open(d.dir);
        check(d2.prints.size() == 12 && d2.print(2).equals(print) && d2.print(0) == null && d2.print(11) == null, "prints round-trip");
        check(d2.developed(2).equals(print) && d2.developedCount() == 3, "a print counts as developed");
        List<File> dev = d2.developed();
        check(dev.size() == 3 && dev.get(0).getName().equals("01_01004.JPG") && dev.get(2).equals(print), "developed frames in frame order, prints included");
        check(d2.negative(2).getPath().endsWith("ROLL001/NEG/DSC01006.JPG"), "negative is filed under the roll: " + d2.negative(2));
        check(d2.source(2).getName().equals("DSC01006.JPG") && d2.source(2).getParentFile().equals(dcim), "source is the original while it is there");
        touch(d2.negative(2), 0);
        new File(d2.frames.get(2)).delete();
        check(d2.source(2).equals(d2.negative(2)), "source is the negative once the original has moved");
        check(d2.preview(print).getPath().endsWith("ROLL001/PRV/DSC01022.JPG") && d2.preview(d2.output(0)).getPath().endsWith("ROLL001/PRV/01_01004.JPG"),
                "previews live with the roll, never in DCIM");
        touch(new File(d2.dir, "NEG/DSC01007.TMP"), 0);
        d2.cleanTemp();
        check(!new File(d2.dir, "NEG/DSC01007.TMP").exists() && d2.negative(2).exists(), "half-copied negative removed, filed one kept");
        // a print must never be counted as an exposure of the roll that's loaded
        List<File> all2 = Library.photos(card);
        List<File> ex = Roll.exposable(all2, Roll.list(card));
        check(all2.contains(print) && !ex.contains(print) && ex.size() == all2.size() - 1, "prints are not exposures");
        check(b1.exposures(ex).size() == 1, "loaded roll still has only its own photo");
        // photo numbers, not file times: the camera reports times hours apart from one power-on to the next
        check(Roll.number(new File(dcim, "DSC04592.JPG")) == 1004592 && Roll.number(new File(card, "LATENT/ROLL001/01_01004.JPG")) == -1,
                "photo numbers from folder and file");
        List<File> before = Library.photos(card);
        Roll n1 = Roll.create(card, "PORTRA4W", 12, before.get(0).lastModified() + 10L * 3600 * 1000, Roll.highest(before));   // a clock 10 h off
        touch(new File(dcim, "DSC01023.JPG"), t + 23 * 10000);
        touch(new File(dcim, "DSC01024.JPG"), t - 99 * 10000);   // a time that looks older than everything
        List<File> nowAll = Roll.exposable(Library.photos(card), Roll.list(card));
        List<File> e1 = Roll.open(n1.dir).exposures(nowAll);
        check(e1.size() == 2 && e1.get(0).getName().equals("DSC01023.JPG") && e1.get(1).getName().equals("DSC01024.JPG"),
                "exposures by number, whatever the file times say: " + e1);
        n1 = Roll.open(n1.dir);
        n1.close(nowAll);
        touch(new File(dcim, "DSC01025.JPG"), t + 25 * 10000);
        check(Roll.open(n1.dir).untilNo == 1001024 && Roll.open(n1.dir).exposures(Roll.exposable(Library.photos(card), Roll.list(card))).size() == 2,
                "a replaced roll stops at its last number");
        // a roll loaded by the time-based version (ROLL008 on the camera) is moved onto numbers
        Roll old = Roll.create(card, "PORTRA4W", 12, t + 10L * 3600 * 1000 * 100);
        List<Roll> rolls = Roll.list(card);
        Roll.upgrade(rolls);
        Roll up = Roll.open(old.dir);
        check(up.afterNo == 1001024, "time-based loaded roll upgraded after the last numbered frame: " + up.afterNo);
        check(up.exposures(Roll.exposable(Library.photos(card), Roll.list(card))).size() == 1, "and finds the photo shot since");

        // a camera crash lost Latent's note of the loaded roll: it was loaded again, so two rolls are open (the
        // A5100's ROLL006 / ROLL007, both starting after the same photo), and two photos were shot
        List<File> beforeCrash = Library.photos(card);
        int top = Roll.highest(beforeCrash);
        for (Roll o : Roll.list(card)) if (o.isOpen() && Roll.LOADED.equals(o.state)) o.close(Roll.exposable(beforeCrash, Roll.list(card)));
        Roll r6 = Roll.create(card, "PORTRA4W", 12, 0, top);
        Roll r7 = Roll.create(card, "PORTRA4W", 12, 0, top);
        touch(new File(dcim, "DSC01030.JPG"), t + 30 * 10000);
        touch(new File(dcim, "DSC01031.JPG"), t + 31 * 10000);
        List<Roll> rs = Roll.list(card);
        check(r6.isOpen() && r7.isOpen() && Roll.inCamera(rs, "").number == r7.number, "with no note, the newest open roll is the one in the camera");
        check(Roll.inCamera(rs, r6.dir.getName()).number == r6.number, "with a note naming an open roll, that one");
        String tidied = Roll.tidy(rs, Roll.exposable(Library.photos(card), rs));
        check(tidied != null && !r6.exists() && r7.exists(), "the older, empty roll is removed: " + tidied);
        List<Roll> after = Roll.list(card);
        Roll cam = Roll.inCamera(after, "");
        List<File> shot = cam.exposures(Roll.exposable(Library.photos(card), after));
        check(cam.number == r7.number && shot.size() == 2 && shot.get(0).getName().equals("DSC01030.JPG"), "the two new photos are on the roll in the camera");
        check(Roll.tidy(after, Roll.exposable(Library.photos(card), after)) == null, "tidying again changes nothing");
        // an older open roll that does have photos is closed with exactly those, not removed
        Roll ra = Roll.create(card, "CUBANNEG", 12, 0, Roll.highest(Library.photos(card)));
        touch(new File(dcim, "DSC01032.JPG"), t + 32 * 10000);
        Roll rb = Roll.create(card, "CUBANNEG", 12, 0, Roll.highest(Library.photos(card)));
        touch(new File(dcim, "DSC01033.JPG"), t + 33 * 10000);
        List<Roll> rs2 = Roll.list(card);
        Roll.tidy(rs2, Roll.exposable(Library.photos(card), rs2));
        Roll ra2 = Roll.open(ra.dir), rb2 = Roll.open(rb.dir);
        check(ra2 != null && !ra2.isOpen() && ra2.frames.size() == 1 && ra2.frames.get(0).endsWith("DSC01032.JPG"), "an older roll keeps its own photo and is closed");
        check(rb2.isOpen() && rb2.exposures(Roll.exposable(Library.photos(card), Roll.list(card))).size() == 1, "the newer roll keeps only the photo after it");
        check(Roll.inCamera(Roll.list(card), "") .number == rb2.number, "and is the one in the camera");

        // an endless roll: no last frame; each return to Latent adds what was shot since
        Roll film = Roll.inCamera(Roll.list(card), "");
        film.close(Roll.exposable(Library.photos(card), Roll.list(card)));   // loading the endless roll replaces it
        Roll inf = Roll.create(card, "TRIX400", Roll.ENDLESS, 0, Roll.highest(Library.photos(card)));
        touch(new File(dcim, "DSC01034.JPG"), t + 34 * 10000);
        touch(new File(dcim, "DSC01035.JPG"), t + 35 * 10000);
        List<Roll> re = Roll.list(card);
        Roll ec = Roll.inCamera(re, "");
        check(ec.number == inf.number && ec.endless(), "the endless roll is the one in the camera");
        check(ec.collect(Roll.exposable(Library.photos(card), re)) == 2 && ec.frames.size() == 2, "back in Latent, it takes the two new photos");
        check(Roll.open(inf.dir).frames.size() == 2 && Roll.open(inf.dir).isOpen(), "saved, and still in the camera with frames");
        check(ec.collect(Roll.exposable(Library.photos(card), re)) == 0, "looking again adds nothing");
        new File(dcim, "DSC01034.JPG").delete();   // its original filed as a negative after developing
        touch(new File(dcim, "DSC01036.JPG"), t + 36 * 10000);
        check(ec.collect(Roll.exposable(Library.photos(card), re)) == 1 && ec.frames.size() == 3, "the next trip adds only the new photo, though an older one has left the camera roll");
        boolean infWaits = false;
        for (Roll w : Roll.undeveloped(Roll.list(card), ec)) infWaits |= w.dir.equals(inf.dir);
        check(infWaits, "its frames wait to develop, though it's the roll in the camera");
        check(Roll.tidy(Roll.list(card), Roll.exposable(Library.photos(card), Roll.list(card))) == null, "tidying leaves it alone");
        Roll ec2 = Roll.open(inf.dir);
        touch(new File(dcim, "DSC01037.JPG"), t + 37 * 10000);
        ec2.close(Roll.exposable(Library.photos(card), Roll.list(card)));
        Roll closed = Roll.open(inf.dir);
        check(!closed.isOpen() && closed.frames.size() == 4, "changing film closes it with every photo, the last one too");
        File ref = Roll.reference(Roll.list(card), null, Roll.exposable(Library.photos(card), Roll.list(card)));
        check(ref != null && ref.getName().equals("DSC01037.JPG"), "looks preview on the newest original Latent shot: " + ref);

        // old ROLL.TXT without prints still reads
        check(Roll.open(a1.dir).prints.isEmpty() && Roll.open(a1.dir).print(0) == null, "rolls without prints read fine");
        photoOrder(new File(card.getParentFile(), "sortcard"));
        developedAll(new File(card.getParentFile(), "photoscard"));
        waiting(new File(card.getParentFile(), "waitcard"));
        away(new File(card.getParentFile(), "awaycard"));
        System.out.println("ROLL OK");
    }

    /** Exit Latent (v0.48.0): photos shot in the camera's own mode after it stay off every roll; Latent's own after that join. */
    static void away(File card) throws Exception {
        File dcim = new File(card, "DCIM/100MSDCF");
        long t = 1700000000000L;
        for (int n = 1; n <= 3; n++) touch(new File(dcim, "DSC0490" + n + ".JPG"), t + n * 1000);
        touch(new File(card, "LATENT/IGNORE.TXT"), 0);
        java.nio.file.Files.write(new File(card, "LATENT/IGNORE.TXT").toPath(), "100MSDCF/DSC04735.JPG\r\n".getBytes("UTF-8"));
        File awayNote = new File(card, "LATENT/AWAY.TXT");
        check(Library.settleAway(card, Library.photos(card)) == null, "no Exit: nothing to settle");
        Library.markAway(card, Roll.highest(Library.photos(card)));   // left with DSC04903 the newest
        check(awayNote.exists() && Library.settleAway(card, Library.photos(card)).contains(" 0 photo(s)") && !awayNote.exists(),
                "back with nothing shot meanwhile: nothing kept off, the note gone");
        Library.markAway(card, Roll.highest(Library.photos(card)));
        touch(new File(dcim, "DSC04904.JPG"), t + 4000);   // the camera's own mode, with your settings
        touch(new File(dcim, "DSC04905.JPG"), t + 5000);
        touch(new File(card, "DCIM/101MSDCF/DSC00001.JPG"), t + 6000);   // ... into the next folder
        String said = Library.settleAway(card, Library.photos(card));
        java.util.List<File> left = Library.withoutIgnored(card, Library.photos(card));
        java.util.Set<String> names = new java.util.HashSet<String>();
        for (File f : left) names.add(f.getName());
        check(said.contains("3 photo(s)") && !awayNote.exists() && left.size() == 3 && names.contains("DSC04903.JPG") && !names.contains("DSC04904.JPG")
                && !names.contains("DSC00001.JPG"), "after Exit, the camera's own shots (into the next folder too) stay off the rolls: " + said);
        String ignore = new String(java.nio.file.Files.readAllBytes(new File(card, "LATENT/IGNORE.TXT").toPath()), "UTF-8");
        check(ignore.startsWith("100MSDCF/DSC04735.JPG") && ignore.contains("101MSDCF/DSC00001.JPG"), "IGNORE.TXT keeps its old lines, the new ones added");
        touch(new File(dcim, "DSC04906.JPG"), t + 7000);   // Latent's next shot, with no Exit since
        check(Library.settleAway(card, Library.photos(card)) == null && Library.withoutIgnored(card, Library.photos(card)).size() == 4,
                "a later shot with no Exit since counts as before");
        Library.markAway(card, Roll.highest(Library.photos(card)));   // Exit, then MENU: staying in Latent
        Library.clearAway(card);
        touch(new File(dcim, "DSC04907.JPG"), t + 8000);   // Latent's next shot
        check(Library.settleAway(card, Library.photos(card)) == null && Library.withoutIgnored(card, Library.photos(card)).size() == 5,
                "Exit called off (MENU): Latent's next shots still join the roll");
        java.nio.file.Files.write(awayNote.toPath(), "garbled".getBytes("UTF-8"));
        check(Library.settleAway(card, Library.photos(card)).contains("unreadable") && !awayNote.exists(), "a damaged AWAY.TXT is removed, nothing kept off");
    }

    /**
     * What develops by itself (Roll.undeveloped): a roll of 24 closed part-shot by Change film waits, as does one whose
     * develop stopped part-way; the roll in the camera doesn't (the camera back develops it), nor a roll fully developed,
     * nor frames whose originals have left the card; an endless roll's new photos do, in the camera or not.
     */
    static void waiting(File card) throws Exception {
        File dcim = new File(card, "DCIM/100MSDCF");
        dcim.mkdirs();
        long t = 1700000000000L;
        for (int i = 1; i <= 3; i++) touch(new File(dcim, "DSC0200" + i + ".JPG"), t + i * 10000);
        Roll a = Roll.create(card, "PORTRA4W", 24, 0, 1002000);   // ROLL001: three shot, then Change film
        List<File> now = Library.photos(card);
        a.close(now);
        Roll b = Roll.create(card, "TRIX400", 24, 0, Roll.highest(now));   // ROLL002: the film in the camera, two shot
        touch(new File(dcim, "DSC02004.JPG"), t + 40000);
        touch(new File(dcim, "DSC02005.JPG"), t + 50000);
        List<Roll> rolls = Roll.list(card);
        Roll inCamera = Roll.inCamera(rolls, b.dir.getName());
        List<Roll> w = Roll.undeveloped(rolls, inCamera);
        Roll a2 = Roll.open(a.dir);
        check(inCamera != null && inCamera.dir.equals(b.dir) && !a2.isOpen() && a2.replaced() && a2.frames.size() == 3,
                "Change film closed the roll of 24 with its three frames; the new roll is in the camera");
        check(w.size() == 1 && w.get(0).dir.equals(a.dir) && w.get(0).toDevelop() == 3, "a roll closed part-shot waits to develop, all three frames");
        // the roll in the camera, finished or not, is the camera back's to develop: never on this list
        Roll bFull = Roll.open(b.dir);
        for (File f : bFull.exposures(Roll.exposable(Library.photos(card), rolls))) bFull.frames.add(f.getPath());
        bFull.state = Roll.DEVELOPING;
        bFull.save();
        rolls = Roll.list(card);
        inCamera = Roll.inCamera(rolls, b.dir.getName());
        w = Roll.undeveloped(rolls, inCamera);
        check(inCamera.dir.equals(b.dir) && w.size() == 1 && w.get(0).dir.equals(a.dir), "the roll in the camera doesn't, even developing");
        // the closed roll's develop stopped after its first frame (the battery, MENU): it waits on, for the other two
        Roll a3 = Roll.open(a.dir);
        touch(a3.output(0), 0);
        rolls = Roll.list(card);
        w = Roll.undeveloped(rolls, Roll.inCamera(rolls, b.dir.getName()));
        check(w.size() == 1 && w.get(0).dir.equals(a.dir) && w.get(0).toDevelop() == 2, "a closed roll half developed still waits, for what's left");
        a3.state = Roll.DEVELOPING;   // (as v0.44.1's sheet left the rolls it developed: open again, by isOpen)
        a3.save();
        rolls = Roll.list(card);
        w = Roll.undeveloped(rolls, Roll.inCamera(rolls, b.dir.getName()));
        check(w.size() == 1 && w.get(0).dir.equals(a.dir) && w.get(0).toDevelop() == 2, "... marked developing too");
        check(Roll.inCamera(rolls, b.dir.getName()).dir.equals(b.dir), "and the camera's roll is still the one the note names");
        // all three developed: nothing left of it to do, whatever its state says
        Roll a4 = Roll.open(a.dir);
        touch(a4.output(1), 0);
        touch(a4.output(2), 0);
        rolls = Roll.list(card);
        check(Roll.undeveloped(rolls, Roll.inCamera(rolls, b.dir.getName())).isEmpty(), "a fully developed roll doesn't wait");
        // a closed roll whose originals have all gone (deleted on the camera): it could only fail, so it doesn't wait
        Roll c = Roll.create(card, "CUBANNEG", 12, 0, Roll.highest(Library.photos(card)));
        File gone = new File(dcim, "DSC02006.JPG");
        touch(gone, t + 60000);
        c.close(Library.photos(card));
        gone.delete();
        rolls = Roll.list(card);
        check(Roll.open(c.dir).frames.size() == 1 && Roll.undeveloped(rolls, Roll.inCamera(rolls, b.dir.getName())).isEmpty(),
                "frames whose originals left the card don't wait");
        touch(new File(c.negative(0).getPath()), 0);   // ... but one filed in NEG still develops
        rolls = Roll.list(card);
        w = Roll.undeveloped(rolls, Roll.inCamera(rolls, b.dir.getName()));
        check(w.size() == 1 && w.get(0).dir.equals(c.dir), "an original filed as its negative still develops");
        new File(c.negative(0).getPath()).delete();
        // an endless roll's new photos wait in the camera too, and the roll of 24 left developing, now not the camera's
        Roll e = Roll.create(card, "NATURAL", Roll.ENDLESS, 0, Roll.highest(Library.photos(card)));
        touch(new File(dcim, "DSC02007.JPG"), t + 70000);
        rolls = Roll.list(card);
        Roll ein = Roll.inCamera(rolls, e.dir.getName());
        ein.collect(Roll.exposable(Library.photos(card), rolls));
        rolls = Roll.list(card);
        w = Roll.undeveloped(rolls, Roll.inCamera(rolls, e.dir.getName()));
        check(w.size() == 2 && w.get(0).dir.equals(b.dir) && w.get(1).dir.equals(e.dir),
                "an endless roll in the camera waits with its new photo, and the roll before it too (oldest first)");
    }

    /**
     * Photos' list: every developed frame on the card, the newest roll first and each roll's newest frame first,
     * prints and frames developed into the roll's folder alike, and a roll whose frame list is missing by its files.
     * A print the card's listing names isn't asked about again.
     */
    static void developedAll(File card) throws Exception {
        File dcim = new File(card, "DCIM/100MSDCF");
        dcim.mkdirs();
        Roll a = Roll.create(card, "CUBANNEG", 12, 0, 1001000);   // ROLL001: frame 1 in software, 2 a print, 3 not developed
        for (int i = 1; i <= 3; i++) a.frames.add(new File(dcim, "DSC0100" + i + ".JPG").getPath());
        touch(a.output(0), 0);
        File p2 = new File(dcim, "DSC01010.JPG");
        touch(p2, 0);
        a.setPrint(1, p2);
        a.state = Roll.DEVELOPED;
        a.save();
        Roll b = Roll.create(card, "TRIX400", Roll.ENDLESS, 0, 1001003);   // ROLL002, endless: three prints, the last one only listed
        File q1 = new File(dcim, "DSC01011.JPG"), q2 = new File(dcim, "DSC01012.JPG"), q3 = new File(dcim, "DSC01013.JPG");
        for (int i = 4; i <= 6; i++) b.frames.add(new File(dcim, "DSC0100" + i + ".JPG").getPath());
        touch(q1, 0);
        touch(q2, 0);
        b.setPrint(0, q1); b.setPrint(1, q2); b.setPrint(2, q3);
        b.save();
        Roll c = Roll.create(card, "PORTRA4W", 24, 0, 1001013);   // ROLL003, from before frame lists: its files alone
        touch(new File(c.dir, "01_01020.JPG"), 0);
        touch(new File(c.dir, "02_01021.JPG"), 0);
        java.util.Set<String> listed = new java.util.HashSet<String>();
        listed.add(p2.getPath()); listed.add(q1.getPath()); listed.add(q3.getPath());   // DSC01012 left out: the card is asked about it
        List<Roll.Shot> all = Roll.developedAll(Roll.list(card), listed);
        StringBuilder got = new StringBuilder();
        for (Roll.Shot s : all) got.append(s.roll.number).append('/').append(s.number).append(" of ").append(s.of).append(' ').append(s.file.getName()).append("; ");
        check(got.toString().equals("3/2 of 2 02_01021.JPG; 3/1 of 2 01_01020.JPG; 2/3 of 3 DSC01013.JPG; 2/2 of 3 DSC01012.JPG; 2/1 of 3 DSC01011.JPG; "
                + "1/2 of 3 DSC01010.JPG; 1/1 of 3 01_01001.JPG; "), "every developed frame, newest roll and frame first: " + got);
        List<Roll.Shot> asked = Roll.developedAll(Roll.list(card), null);
        check(asked.size() == 6 && asked.get(2).file.getName().equals("DSC01012.JPG"), "with no listing, each print is asked about: DSC01013 isn't there");
        check(Roll.developedAll(new java.util.ArrayList<Roll>(), listed).isEmpty(), "no rolls: nothing");
    }

    /**
     * The card's photos newest first, each file's time now read once: exactly the order of v0.44's sort
     * (which asked the card for both times in every comparison), equal times and mixed folders included.
     */
    static void photoOrder(File card) throws Exception {
        long t = 1700000000000L;
        String[] folders = { "100MSDCF", "101MSDCF", "102_0101", "100MSDCF/SUB" };
        java.util.Random rnd = new java.util.Random(45);
        int made = 0;
        for (int i = 0; i < 160; i++) {
            String folder = folders[rnd.nextInt(folders.length)];
            String name = "DSC0" + (1000 + rnd.nextInt(40)) + (rnd.nextInt(5) == 0 ? ".jpeg" : ".JPG");   // the same names recur across folders
            File f = new File(card, "DCIM/" + folder + "/" + name);
            if (f.exists()) continue;
            touch(f, t + rnd.nextInt(12) * 2000);   // twelve times only: plenty of photos share one
            made++;
        }
        touch(new File(card, "DCIM/100MSDCF/EMPTY001.JPG"), t);
        new FileOutputStream(new File(card, "DCIM/100MSDCF/EMPTY001.JPG")).close();   // empty: never a photo
        touch(new File(card, "DCIM/101MSDCF/NOTES.TXT"), t);
        java.util.List<File> now = Library.photos(card), old = oldPhotos(card);
        check(now.size() == made && now.equals(old), "photos: " + now.size() + " newest first, the same order as v0.44's sort (equal times, mixed folders, same names)");
        int ties = 0;
        for (int i = 1; i < now.size(); i++) if (now.get(i).lastModified() == now.get(i - 1).lastModified()) ties++;
        check(ties > 100, "  (" + ties + " neighbours share a time)");
        // the same comparison on any input order, a stable sort: always the old order, ties as listed
        java.util.List<File> in = new java.util.ArrayList<File>(old);
        boolean same = true;
        for (int k = 0; k < 200 && same; k++) {
            java.util.Collections.shuffle(in, rnd);
            same = Library.newestFirst(in).equals(oldSort(new java.util.ArrayList<File>(in)));
        }
        check(same, "the sort matches v0.44's on 200 shuffled listings");
    }

    /** v0.44's Library.photos, as it was. */
    static java.util.List<File> oldPhotos(File card) {
        java.util.List<File> out = new java.util.ArrayList<File>();
        oldWalk(new File(card, "DCIM"), out, 0);
        return oldSort(out);
    }

    static java.util.List<File> oldSort(java.util.List<File> out) {
        java.util.Collections.sort(out, new java.util.Comparator<File>() {
            public int compare(File a, File b) {
                long d = b.lastModified() - a.lastModified();
                return d < 0 ? -1 : d > 0 ? 1 : a.getName().compareTo(b.getName());
            }
        });
        return out;
    }

    static void oldWalk(File dir, java.util.List<File> out, int depth) {
        File[] files = dir.listFiles();
        if (files == null || depth > 3) return;
        for (File f : files) {
            if (f.isDirectory()) oldWalk(f, out, depth + 1);
            else if (Library.isJpeg(f.getName()) && f.length() > 0) out.add(f);
        }
    }

    static void touch(File f, long time) throws Exception {
        f.getParentFile().mkdirs();
        FileOutputStream o = new FileOutputStream(f);
        o.write(1);
        o.close();
        if (time > 0) f.setLastModified(time);
    }

    static void check(boolean ok, String what) {
        System.out.println((ok ? "  pass  " : "  FAIL  ") + what);
        if (!ok) System.exit(1);
    }
}
