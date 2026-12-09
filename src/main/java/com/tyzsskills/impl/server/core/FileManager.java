package com.tyzsskills.impl.server.core;

import com.google.gson.*;
import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums;
import com.tyzsskills.api.model.SkillConfiguration;
import com.tyzsskills.api.records.SkillPrefab;
import com.tyzsskills.api.records.SpellPrefab;
import com.tyzsskills.api.records.SpellProperty;
import com.tyzsskills.api.tools.JsonLoadTools;
import com.tyzsskills.impl.server.Level.LevelManager;
import com.tyzsskills.impl.server.Level.LevelPoolPreset;
import com.tyzsskills.impl.server.categories.CategoryLoader;
import com.tyzsskills.impl.server.categories.CategoryPreset;
import com.tyzsskills.impl.server.skills.Skill;
import com.tyzsskills.impl.server.skills.SkillLoader;
import com.tyzsskills.impl.server.spells.Spell;
import com.tyzsskills.impl.server.spells.SpellLoader;
import com.tyzsskills.impl.server.xp.XpGainRegistry;
import com.tyzsskills.impl.server.xp.XpValuePresets;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ApiStatus.Internal
public class FileManager {
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(Skill.class, Skill.SKILL_SERIALIZER)
            .registerTypeAdapter(SkillConfiguration.class, SkillConfiguration.CONFIG_SERIALIZER)
            .registerTypeAdapter(Spell.class, Spell.SPELL_SERIALIZER)
            .registerTypeAdapter(SpellProperty.class, SpellProperty.SERIALIZER)
            .create();

    private static final List<SkillPrefab> skillPrefabQueue = new ArrayList<>();
    public static void registerSkillPrefab(@NotNull SkillPrefab prefab){
        skillPrefabQueue.add(prefab);
    }

    private static final List<SpellPrefab> spellPrefabQueue = new ArrayList<>();
    public static void registerSpellPrefab(@NotNull SpellPrefab prefab){
        spellPrefabQueue.add(prefab);
    }

    public static final String BLOCK_VALUES_KEY = "block-xp-values";
    public static final String ENTITY_VALUES_KEY = "entity-xp-values";
    public static final String FOOD_VALUES_KEY = "food-xp-values";
    public static final String LEVEL_POOL_KEY = "level-pool";
    public static final String CATEGORIES_KEY = "categories";


    //PATHS
    @NotNull
    private static Path getBasePath(@NotNull MinecraftServer server){
        return server.getServerDirectory().resolve("config").resolve("tyzs_skills");
    }
    @NotNull
    private static Path getDefaultSkillPath(@NotNull MinecraftServer server){
        return getBasePath(server).resolve("default").resolve("skills");
    }
    @NotNull
    private static Path getDefaultSpellPath(@NotNull MinecraftServer server){
        return getBasePath(server).resolve("default").resolve("spells");
    }
    @NotNull
    private static Path getDefaultDataPath(@NotNull MinecraftServer server){
        return getBasePath(server).resolve("default").resolve("data");
    }
    @NotNull
    private static Path getCustomSkillPath(@NotNull MinecraftServer server){
        return getBasePath(server).resolve("custom").resolve("skills");
    }
    @NotNull
    private static Path getCustomSpellPath(@NotNull MinecraftServer server){
        return getBasePath(server).resolve("custom").resolve("spells");
    }
    @NotNull
    private static Path getCustomDataPath(@NotNull MinecraftServer server){
        return getBasePath(server).resolve("custom").resolve("data");
    }

    //INIT FOR FILES/FOLDERS
    public static void init(@NotNull MinecraftServer server) throws IOException {
        clearDefaultPath(server);

        Files.createDirectories(getDefaultSkillPath(server));
        Files.createDirectories(getDefaultSpellPath(server));
        Files.createDirectories(getDefaultDataPath(server));

        Files.createDirectories(getCustomSkillPath(server));
        Files.createDirectories(getCustomSpellPath(server));
        Files.createDirectories(getCustomDataPath(server));

        Settings.Server.readSettings();

        FileManager.writeDefaultSkills(server);
        FileManager.writeDefaultData(server);

        FileManager.readSkills(server);
        FileManager.readData(server);
    }

    public static void reload(@NotNull MinecraftServer server) throws IOException{
        Settings.Server.readSettings();

        FileManager.readSkills(server);
        FileManager.readData(server);
    }


    //WRITING
    private static void writeDefaultSkills(@NotNull MinecraftServer server) throws IOException {
        for(var prefab : skillPrefabQueue){
            var skill = new Skill(prefab.active(), prefab.id(),
                    prefab.prices(), prefab.type(), prefab.category(),
                    prefab.icon(), prefab.displayName(), prefab.description(), prefab.modifiers(), prefab.customValues(),
                    prefab.config()
            );
            writeFile(skill , getDefaultSkillPath(server), skill.getId());
        }

        for(var prefab : spellPrefabQueue){
            var spell = new Spell(prefab.active(), prefab.id(), prefab.price(),
                    prefab.icon(), prefab.displayName(), prefab.description(), prefab.properties()
            );
            writeFile(spell , getDefaultSpellPath(server), spell.getId());
        }
    }
    private static void writeDefaultData(@NotNull MinecraftServer server) throws IOException {
        Path targetPath = getDefaultDataPath(server);

        writeDefaultDataMap(XpValuePresets.getBlockValuesPreset(), targetPath, BLOCK_VALUES_KEY);
        writeDefaultDataMap(XpValuePresets.getEntityValuesPreset(), targetPath, ENTITY_VALUES_KEY);
        writeDefaultDataMap(XpValuePresets.getFoodValuesPreset(), targetPath, FOOD_VALUES_KEY);

        writeDefaultDataMap(LevelPoolPreset.getLevelDataPreset(), targetPath, LEVEL_POOL_KEY);

        var categoriesObj = new JsonObject();
        categoriesObj.addProperty("behavior", Enums.FileBehavior.MERGE.name());
        categoriesObj.add("categories", gson.toJsonTree(CategoryPreset.getCategoryPreset()));
        writeFile(categoriesObj, targetPath, CATEGORIES_KEY);
    }

    //READING
    private static void readSkills(@NotNull MinecraftServer server) throws IOException {
        walkThroughSkills(getDefaultSkillPath(server), true);
        walkThroughSkills(getCustomSkillPath(server), false);

        SkillLoader.finalizePreLoading();

        walkThroughSpells(getDefaultSpellPath(server), true);
        walkThroughSpells(getCustomSpellPath(server), false);

        SpellLoader.finalizePreloading();
    }
    private static void readData(@NotNull MinecraftServer server) throws IOException{
        var defaultPath = getDefaultDataPath(server);
        var customPath = getCustomDataPath(server);

        var blockFile = Path.of(BLOCK_VALUES_KEY + ".json");
        readDataObject(customPath.resolve(blockFile), defaultPath.resolve(blockFile), XpGainRegistry::loadBlockMap);

        var entityFile = Path.of(ENTITY_VALUES_KEY + ".json");
        readDataObject(customPath.resolve(entityFile), defaultPath.resolve(entityFile), XpGainRegistry::loadEntityMap);

        var foodFile = Path.of(FOOD_VALUES_KEY + ".json");
        readDataObject(customPath.resolve(foodFile), defaultPath.resolve(foodFile), XpGainRegistry::loadFoodMap);

        var levelFile = Path.of(LEVEL_POOL_KEY + ".json");
        readDataObject(customPath.resolve(levelFile), defaultPath.resolve(levelFile), LevelManager::parsePool);

        var categoryFile = Path.of(CATEGORIES_KEY + ".json");
        readCategoriesData(customPath.resolve(categoryFile), defaultPath.resolve(categoryFile), CategoryLoader::loadCategories);
    }

    //UTILS
    private static <T> void writeFile(@NotNull T obj, @NotNull Path path, @NotNull String fileName) throws IOException {
        if(!Files.exists(path) || obj instanceof String) return;
        Files.writeString(path.resolve(fileName + ".json"), gson.toJson(obj));
    }
    private static void writeJsonObject(@NotNull JsonObject obj, @NotNull Path file) {
        try {Files.writeString(file, gson.toJson(obj));}
        catch (IOException ex) {
            ErrorManager.registerLoadError("cleaning " + file.getFileName(), ex.getMessage(), false);
        }
    }
    private static @Nullable JsonElement readFile(@NotNull Path path) throws IOException {
        if (!Files.exists(path)) return null;
        return JsonParser.parseString(Files.readString(path));
    }
    private static void processFile(@NotNull Path file, @NotNull Consumer<JsonObject> action){
        try {
            var obj = readFile(file);
            if(obj != null && obj.isJsonObject()) action.accept(obj.getAsJsonObject());
        }
        catch (JsonSyntaxException ex) {
            ErrorManager.registerLoadError("parsing " + file.getFileName(), "JSON Syntax error", false);
        }
        catch (Exception ex){
            ErrorManager.registerLoadError("loading " + file.getFileName(), ex.getMessage(), false);
        }
    }
    private static void walkThroughSkills(@NotNull Path path, boolean isDefault) throws IOException {
        if(!Files.exists(path)) return;

        try(var stream = Files.walk(path)) {
            stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json"))
                    .forEach(file -> processFile(file, (obj) -> {
                        var cleaned = SkillLoader.preLoadSkill(obj, String.valueOf(file.getFileName()), isDefault);
                        if (!isDefault && cleaned != null) writeJsonObject(cleaned, file);
                    }));
        }
    }
    private static void walkThroughSpells(@NotNull Path path, boolean isDefault) throws IOException {
        if(!Files.exists(path)) return;

        try(var stream = Files.walk(path)) {
            stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json"))
                    .forEach(file -> processFile(file, (obj) -> {
                        var cleaned = SpellLoader.preloadSpell(obj, String.valueOf(file.getFileName()), isDefault);
                        if (!isDefault && cleaned != null) writeJsonObject(cleaned, file);
                    }));
        }
    }
    private static void readDataObject(@NotNull Path customFile, @NotNull Path defaultFile, @NotNull Consumer<JsonObject> action) throws IOException {
        var defaultElem = readFile(defaultFile);
        if(defaultElem == null || !defaultElem.isJsonObject()) return;
        var defaultObj = defaultElem.getAsJsonObject();

        if(!Files.exists(customFile)) {
            action.accept(stripMetaKeys(defaultObj));
            return;
        }

        try {
            var customElem = readFile(customFile);
            if(customElem == null || !customElem.isJsonObject()) {
                ErrorManager.registerLoadError("loading " + customFile.getFileName(), "Expected a JSON object", false);
                action.accept(stripMetaKeys(defaultObj));
                return;
            }

            var customObj = customElem.getAsJsonObject();
            var behavior = resolveBehavior(customObj, String.valueOf(customFile.getFileName()));

            if(behavior == Enums.FileBehavior.OVERWRITE) {
                action.accept(stripMetaKeys(customObj));
                return;
            }

            var cleaned = JsonCleaner.cleanData(defaultObj, customObj);
            if(cleaned != null && !cleaned.equals(customObj)) writeJsonObject(cleaned, customFile);

            var effectiveCustom = cleaned != null ? cleaned : customObj;
            var merged = JsonMerger.mergeData(defaultObj, effectiveCustom);
            action.accept(stripMetaKeys(merged));
        }
        catch(JsonSyntaxException ex) {
            ErrorManager.registerLoadError("parsing " + customFile.getFileName(), "JSON Syntax error", false);
            action.accept(stripMetaKeys(defaultObj));
        }
    }
    private static void readCategoriesData(@NotNull Path customFile, @NotNull Path defaultFile, @NotNull Consumer<JsonArray> action) throws IOException {
        var defaultElem = readFile(defaultFile);
        if(defaultElem == null || !defaultElem.isJsonObject()) return;

        var defaultObj = defaultElem.getAsJsonObject();
        var defaultArray = defaultObj.getAsJsonArray("categories");

        if(!Files.exists(customFile)) {
            action.accept(defaultArray);
            return;
        }

        try {
            var customElem = readFile(customFile);
            if(customElem == null) {
                action.accept(defaultArray);
                return;
            }

            if(customElem.isJsonArray()) {
                ErrorManager.registerCompWarn(String.valueOf(customFile.getFileName()), "legacy array format detected, loaded as OVERWRITE", false);
                action.accept(customElem.getAsJsonArray());
                return;
            }

            if(!customElem.isJsonObject()) {
                ErrorManager.registerLoadError("loading " + customFile.getFileName(), "Invalid categories format", false);
                action.accept(defaultArray);
                return;
            }

            var customObj = customElem.getAsJsonObject();
            var behavior = resolveBehavior(customObj, String.valueOf(customFile.getFileName()));

            if(behavior == Enums.FileBehavior.OVERWRITE) {
                if(customObj.has("categories") && customObj.get("categories").isJsonArray()) {
                    action.accept(customObj.getAsJsonArray("categories"));
                }
                else {
                    ErrorManager.registerLoadError("loading " + customFile.getFileName(), "Missing 'categories' array", false);
                    action.accept(defaultArray);
                }
                return;
            }

            var cleaned = JsonCleaner.cleanCategories(defaultObj, customObj);
            if(cleaned != null && !cleaned.equals(customObj)) writeJsonObject(cleaned, customFile);

            var effectiveCustom = cleaned != null ? cleaned : customObj;
            if(effectiveCustom.has("categories") && effectiveCustom.get("categories").isJsonArray()) {
                action.accept(JsonMerger.mergeArrayByKey(defaultArray, effectiveCustom.getAsJsonArray("categories"), "id"));
            }
            else action.accept(defaultArray);

        }
        catch (JsonSyntaxException ex) {
            ErrorManager.registerLoadError("parsing " + customFile.getFileName(), "JSON Syntax error", false);
            action.accept(defaultArray);
        }
    }
    private static void clearDefaultPath(@NotNull MinecraftServer server) throws IOException {
        Path[] defaultPaths = new Path[]{getDefaultDataPath(server), getDefaultSpellPath(server), getDefaultSkillPath(server)};

        for (var path : defaultPaths){
            if (!Files.exists(path)) continue;

            try (Stream<Path> walk = Files.walk(path)) {
                walk.sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            }
        }
    }
    private static <T> void writeDefaultDataMap(@NotNull T preset, @NotNull Path path, @NotNull String fileName) throws IOException {
        var obj = new JsonObject();
        obj.addProperty("behavior", Enums.FileBehavior.MERGE.name());
        for(var entry : gson.toJsonTree(preset).getAsJsonObject().entrySet()) {
            obj.add(entry.getKey(), entry.getValue());
        }

        writeFile(obj, path, fileName);
    }
    private static @NotNull Enums.FileBehavior resolveBehavior(@NotNull JsonObject obj, @NotNull String filename) {
        if(!obj.has("behavior")) return Enums.FileBehavior.OVERWRITE;

        var parsed = JsonLoadTools.getSafeEnum(obj, "behavior", Enums.FileBehavior.class);
        if(parsed != null) return parsed;

        ErrorManager.registerCompWarn(filename, "invalid behavior (expected MERGE or OVERWRITE), defaulting to OVERWRITE", false);
        return Enums.FileBehavior.OVERWRITE;
    }
    private static @NotNull JsonObject stripMetaKeys(@NotNull JsonObject obj) {
        var copy = obj.deepCopy();
        copy.remove("behavior");
        copy.remove("lock");
        return copy;
    }
}
