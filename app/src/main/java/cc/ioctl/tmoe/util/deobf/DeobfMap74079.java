package cc.ioctl.tmoe.util.deobf;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Embedded deobfuscation map for Telegram 13.4.4 (versionCode 74079, R8 obfuscated).
 * Keyed by original member names used by TMoe; values are the renamed forms.
 * Generated offline by fingerprinting the shipped dex against the 13.4.4 source.
 */
final class DeobfMap74079 {
    private DeobfMap74079() {
    }

    static final Map<String, String> CLASS_MAP;
    static final Map<String, String> METHOD_MAP;
    static final Map<String, String> FIELD_MAP;

    static {
        Map<String, String> c = new HashMap<>();
        // org.telegram.messenger
        c.put("org.telegram.messenger.ApplicationLoader", "org.telegram.messenger.a");
        c.put("org.telegram.messenger.MessagesController", "l87");
        c.put("org.telegram.messenger.MessageObject", "e07");
        c.put("org.telegram.messenger.ChatObject", "da2");
        c.put("org.telegram.messenger.UserObject", "r5c");
        c.put("org.telegram.messenger.SharedConfig", "k9a");
        c.put("org.telegram.messenger.SendMessagesHelper", "j3a");
        c.put("org.telegram.messenger.MessagesStorage", "ab7");
        c.put("org.telegram.messenger.LocaleController", "a76");
        c.put("org.telegram.messenger.UserConfig", "e5c");
        c.put("org.telegram.messenger.MediaDataController", "pn6");
        c.put("org.telegram.messenger.AccountInstance", "i5");
        c.put("org.telegram.messenger.BaseController", "xc0");
        c.put("org.telegram.messenger.FileLog", "q74");
        c.put("org.telegram.messenger.BuildVars", "xx0");
        c.put("org.telegram.messenger.Emoji", "hl");
        c.put("org.telegram.messenger.NotificationCenter", "fj7");
        // org.telegram.ui.ActionBar
        c.put("org.telegram.ui.ActionBar.BaseFragment", "org.telegram.ui.ActionBar.e");
        c.put("org.telegram.ui.ActionBar.ActionBar", "org.telegram.ui.ActionBar.a");
        c.put("org.telegram.ui.ActionBar.ActionBarMenu", "p6");
        c.put("org.telegram.ui.ActionBar.ActionBarMenuItem", "p7");
        c.put("org.telegram.ui.ActionBar.ActionBarMenuSubItem", "y7");
        c.put("org.telegram.ui.ActionBar.INavigationLayout", "tg5");
        c.put("org.telegram.ui.ActionBar.NavigationParams", "qg5");
        c.put("org.telegram.ui.ActionBar.Theme", "gib");
        // org.telegram.ui
        c.put("org.telegram.ui.ChatActivity", "rr1");
        c.put("org.telegram.ui.DialogsActivity", "bf3");
        c.put("org.telegram.ui.SettingsActivity", "j6a");
        c.put("org.telegram.ui.ChatEditActivity", "l62");
        c.put("org.telegram.ui.ChatUsersActivity", "ed2");
        c.put("org.telegram.ui.TopicsFragment", "utb");
        c.put("org.telegram.ui.SettingsActivity$SettingCell$Factory", "f6a");
        // org.telegram.ui.Cells / Adapters / Components
        c.put("org.telegram.ui.Cells.ChatMessageCell", "c92");
        c.put("org.telegram.ui.Cells.UserCell", "b5c");
        c.put("org.telegram.ui.Adapters.MentionsAdapter", "ax6");
        c.put("org.telegram.ui.Adapters.ContactsAdapter", "tr2");
        c.put("org.telegram.ui.Components.BulletinFactory", "vz0");
        c.put("org.telegram.ui.Components.Bulletin", "uz0");
        c.put("org.telegram.ui.Components.SharedMediaLayout", "pda");
        c.put("org.telegram.ui.Components.ChatGreetingsView", "e72");
        c.put("org.telegram.ui.Components.UItem", "g2c");
        c.put("org.telegram.ui.Components.RecyclerListView", "l29");
        c.put("org.telegram.ui.Components.LayoutHelper", "wje");
        c.put("org.telegram.ui.Components.Spoilers.SpoilerEffect", "wja"); // extends Drawable, renderWithRipple=h, addSpoilers=a/b/c
        c.put("org.telegram.ui.Components.spoilers.SpoilerEffect", "wja"); // legacy package spelling
        c.put("org.telegram.ui.Components.UniversalAdapter", "f2c"); // AdapterWithDiffUtils base
        CLASS_MAP = Collections.unmodifiableMap(c);

        Map<String, String> m = new HashMap<>();
        // MessagesController
        m.put("org.telegram.messenger.MessagesController#isChatNoForwards", "m2"); // (TLRPC.Chat)Z
        m.put("org.telegram.messenger.MessagesController#isPeerNoForwards", "E2"); // (long)Z
        // MessageObject
        m.put("org.telegram.messenger.MessageObject#canForwardMessage", "w"); // ()Z
        m.put("org.telegram.messenger.MessageObject#isSecretMedia", "m4"); // static (TLRPC.Message)Z
        m.put("org.telegram.messenger.MessageObject#hasMediaSpoilers", "u2"); // ()Z
        // ChatObject
        m.put("org.telegram.messenger.ChatObject#isChannel", "T"); // (TLRPC.Chat)Z
        m.put("org.telegram.messenger.ChatObject#hasAdminRights", "N"); // (TLRPC.Chat)Z
        // LocaleController
        m.put("org.telegram.messenger.LocaleController#getString(String)", "K0"); // static (String)String
        // BulletinFactory
        m.put("org.telegram.ui.Components.BulletinFactory#of", "b0"); // (BaseFragment)BulletinFactory
        // SettingsActivity (UItem-based settings list)
        m.put("org.telegram.ui.SettingsActivity#fillItems", "a0"); // (ArrayList)V
        // real click handler: reads UItem.id, packed-switch, presents fragments.
        // R8 pruned the unused (view, position, x, y) params of onClick(UItem,View,int,float,float).
        m.put("org.telegram.ui.SettingsActivity#onClick", "i0"); // (UItem)V
        // UItem (obfuscated build dropped Factory.of overloads via R8 inlining;
        // construct items manually through ofFactory + field sets instead)
        m.put("org.telegram.ui.Components.UItem#ofFactory", "L"); // static (Class)UItem
        // ActionBarLayout (INavigationLayout impl)
        m.put("org.telegram.ui.ActionBar.ActionBarLayout#presentFragment", "Q"); // (NavigationParams)Z
        METHOD_MAP = Collections.unmodifiableMap(m);

        Map<String, String> f = new HashMap<>();
        // MessageObject
        f.put("org.telegram.messenger.MessageObject#messageOwner", "k"); // TLRPC.Message
        // UItem (field names verified against SettingCell.Factory.bindView in the dex)
        f.put("org.telegram.ui.Components.UItem#id", "d"); // int
        f.put("org.telegram.ui.Components.UItem#iconResId", "k"); // int
        f.put("org.telegram.ui.Components.UItem#text", "m"); // CharSequence
        f.put("org.telegram.ui.Components.UItem#subtext", "n"); // CharSequence
        f.put("org.telegram.ui.Components.UItem#textValue", "o"); // CharSequence
        f.put("org.telegram.ui.Components.UItem#longValue", "C"); // long
        FIELD_MAP = Collections.unmodifiableMap(f);
    }

    /**
     * Fingerprint probe run at package-load time (HostInfo is not populated yet,
     * so the versionCode is unavailable there). Confirms that this map fits the
     * loaded dex: MessagesController must be "l87" with a boolean m2(TLRPC.Chat),
     * and SettingsActivity must be "j6a" with a0(ArrayList).
     */
    static boolean probe(ClassLoader loader) {
        try {
            Class<?> messagesController = loader.loadClass("l87");
            boolean foundIsChatNoForwards = false;
            for (Method m : messagesController.getDeclaredMethods()) {
                if ("m2".equals(m.getName()) && m.getReturnType() == boolean.class) {
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 1 && "org.telegram.tgnet.TLRPC$Chat".equals(params[0].getName())) {
                        foundIsChatNoForwards = true;
                        break;
                    }
                }
            }
            if (!foundIsChatNoForwards) {
                return false;
            }
            Class<?> settingsActivity = loader.loadClass("j6a");
            for (Method m : settingsActivity.getDeclaredMethods()) {
                if ("a0".equals(m.getName())) {
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 1 && "java.util.ArrayList".equals(params[0].getName())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
