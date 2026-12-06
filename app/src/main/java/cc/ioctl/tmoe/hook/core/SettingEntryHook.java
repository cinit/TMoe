package cc.ioctl.tmoe.hook.core;

import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import java.lang.reflect.Method;
import java.util.ArrayList;

import cc.ioctl.tmoe.R;
import cc.ioctl.tmoe.fragment.SettingsFragment;
import cc.ioctl.tmoe.lifecycle.Parasitics;
import cc.ioctl.tmoe.rtti.ProxyFragmentRttiHandler;
import cc.ioctl.tmoe.ui.LocaleController;
import cc.ioctl.tmoe.util.HostInfo;
import cc.ioctl.tmoe.util.Initiator;
import cc.ioctl.tmoe.util.Reflex;
import cc.ioctl.tmoe.util.Utils;
import cc.ioctl.tmoe.util.deobf.TgDeobf;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

public class SettingEntryHook implements Initializable, ProfileActivityRowHook.Callback {
    public static final SettingEntryHook INSTANCE = new SettingEntryHook();

    private SettingEntryHook() {
    }

    private static final String TMOE_SETTINGS_ROW = "TMOE_SETTINGS_ROW";
    private static final int TMOE_SETTINGS_ITEM_ID = 0x7F0E0001;
    private static final int SETTINGS_ACTIVITY_LANGUAGE_ITEM_ID = 10;
    private static final int SETTINGS_ACTIVITY_ICON_COLOR_TOP = 0xFFB07AF5;
    private static final int SETTINGS_ACTIVITY_ICON_COLOR_BOTTOM = 0xFF8C57E8;
    private static boolean sSettingsActivityHooked = false;

    private boolean mInitialized = false;

    @Override
    public boolean initialize() {
        if (mInitialized) {
            return true;
        }
        ProfileActivityRowHook.addCallback(this);
        hookSettingsActivityEntry();
        mInitialized = true;
        return true;
    }

    private static void presentTMoeSettingsFragment(@NonNull Object parentFragment) {
        ViewGroup parentLayout = ProxyFragmentRttiHandler.staticGetParentLayout(parentFragment);
        if (parentLayout != null) {
            ProxyFragmentRttiHandler.staticPresentFragment(parentLayout, new SettingsFragment(), false);
        }
    }

    @Override
    public boolean onBindViewHolder(@NonNull String key, @NonNull Object holder, @NonNull Object adpater, @NonNull Object profileActivity) {
        if (!TMOE_SETTINGS_ROW.equals(key)) {
            return false;
        }
        FrameLayout textCell = (FrameLayout) Reflex.getInstanceObjectOrNull(holder, "itemView");
        if (textCell != null) {
            // color and theme is already set by Telegram, we only need to set the text and icon
            // textCell.setTextAndIcon(text, iconResId, true)
            // inject resources
            Parasitics.injectModuleResources(textCell.getContext().getResources());
            Parasitics.injectModuleResources(HostInfo.getApplication().getResources());
            String text = LocaleController.getString("TMoeSettings", R.string.TMoeSettings);
            int iconResId = R.drawable.ic_setting_hex_outline_24;
            try {
                try {
                    Reflex.invokeVirtual(textCell, "setTextAndIcon", text, iconResId, true,
                            CharSequence.class, int.class, boolean.class, void.class);
                } catch (NoSuchMethodException e) {
                    Reflex.invokeVirtual(textCell, "setTextAndIcon", text, iconResId, true,
                            String.class, int.class, boolean.class, void.class);
                }
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        } else {
            Utils.loge(new IllegalStateException("textCell is null"));
        }
        return true;
    }

    @Override
    public int getItemViewType(@NonNull String key, @NonNull Object adapter, @NonNull Object profileActivity) {
        if (TMOE_SETTINGS_ROW.equals(key)) {
            return 4;
        }
        return -1;
    }

    @Override
    public boolean onItemClicked(@NonNull String key, @NonNull Object adapter, @NonNull Object profileActivity) {
        if (TMOE_SETTINGS_ROW.equals(key)) {
            presentTMoeSettingsFragment(profileActivity);
            return false;
        }
        return false;
    }

    @Override
    public void onInsertRow(@NonNull ProfileActivityRowHook.RowManipulator manipulator, @NonNull Object profileActivity) {
        // put our fields into the list just before the language row
        int targetRow = manipulator.getRowIdForField("languageRow");
        if (targetRow <= 0) {
            // languageRow is not, not user setting, so we can't do anything
            return;
        }
        manipulator.insertRowAtPosition(TMOE_SETTINGS_ROW, targetRow);
    }

    private static void hookSettingsActivityEntry() {
        if (sSettingsActivityHooked) {
            return;
        }
        try {
            Class<?> kSettingsActivity = Initiator.load("org.telegram.ui.SettingsActivity");
            if (kSettingsActivity == null) {
                // old versions do not have SettingsActivity, keep legacy ProfileActivity hook only
                return;
            }
            Class<?> kSettingCellFactory = Initiator.load("org.telegram.ui.SettingsActivity$SettingCell$Factory");
            if (kSettingCellFactory == null) {
                Utils.loge("unable to find SettingsActivity$SettingCell$Factory");
                return;
            }

            // Telegram >= 13.x: fillItems(ArrayList) [1 arg]; older: fillItems(ArrayList, UniversalAdapter)
            String fillItemsName = TgDeobf.mn("org.telegram.ui.SettingsActivity", "fillItems");
            Method fillItems = null;
            for (Method m : kSettingsActivity.getDeclaredMethods()) {
                if (fillItems == null && fillItemsName.equals(m.getName())
                        && (m.getParameterTypes().length == 1 || m.getParameterTypes().length == 2)
                        && ArrayList.class.isAssignableFrom(m.getParameterTypes()[0])) {
                    fillItems = m;
                }
            }
            // Click handler shapes by build: R8-pruned onClick(UItem); source
            // onClick(UItem,View,int,float,float); older builds onClick 5 params
            // starting with (int/UItem,...). Prefer the most specific match.
            String onClickName = TgDeobf.mn("org.telegram.ui.SettingsActivity", "onClick");
            Method onClick = null;
            Method onClickFallback = null;
            for (Method m : kSettingsActivity.getDeclaredMethods()) {
                if (!onClickName.equals(m.getName())) {
                    continue;
                }
                Class<?>[] paramTypes = m.getParameterTypes();
                if (paramTypes.length == 1) {
                    onClick = m; // (UItem)V — R8-pruned, this is the real dispatcher
                    break;
                } else if (paramTypes.length == 2 && m.getReturnType() == boolean.class) {
                    if (onClickFallback == null) {
                        onClickFallback = m;
                    }
                } else if (paramTypes.length == 5) {
                    if (onClickFallback == null) {
                        onClickFallback = m;
                    }
                }
            }
            if (onClick == null) {
                onClick = onClickFallback;
            }
            if (fillItems == null || onClick == null) {
                Utils.loge("unable to find SettingsActivity#fillItems or #onClick");
                return;
            }

            XposedBridge.hookMethod(fillItems, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (!(param.args[0] instanceof ArrayList)) {
                        return;
                    }
                    @SuppressWarnings("unchecked")
                    ArrayList<Object> items = (ArrayList<Object>) param.args[0];
                    if (items.isEmpty()) {
                        return;
                    }
                    int insertAt = findSettingsActivityLanguageItemIndex(items);
                    if (insertAt < 0 || containsSettingsActivityItem(items, TMOE_SETTINGS_ITEM_ID)) {
                        return;
                    }
                    Object item = createSettingsActivityItem();
                    if (item != null) {
                        items.add(insertAt, item);
                    }
                }
            });

            XposedBridge.hookMethod(onClick, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Object item = param.args[0];
                    if (getSettingsActivityItemId(item) == TMOE_SETTINGS_ITEM_ID) {
                        presentTMoeSettingsFragment(param.thisObject);
                        param.setResult(null);
                    }
                }
            });
            sSettingsActivityHooked = true;
        } catch (Throwable e) {
            Utils.loge(e);
        }
    }

    private static Object createSettingsActivityItem() {
        try {
            Class<?> kUItem = Initiator.load("org.telegram.ui.Components.UItem");
            Class<?> kFactory = Initiator.load("org.telegram.ui.SettingsActivity$SettingCell$Factory");
            if (kUItem == null || kFactory == null) {
                Utils.loge("unable to find UItem or SettingCell$Factory");
                return null;
            }
            // make sure the factory's static setup() has run (getFactory throws otherwise).
            // fillItems itself already created SettingCell rows at this point, so this is
            // a no-op in practice, but force initialization anyway to be safe.
            Class.forName(kFactory.getName(), true, kFactory.getClassLoader());
            Parasitics.injectModuleResources(HostInfo.getApplication().getResources());
            String text = LocaleController.getString("TMoeSettings", R.string.TMoeSettings);
            Object item = Reflex.invokeStatic(kUItem,
                    TgDeobf.mn("org.telegram.ui.Components.UItem", "ofFactory"),
                    kFactory, Class.class, kUItem);
            // mirror SettingsActivity.SettingCell.Factory.of(id, colorTop, colorBottom, icon, title, null, null)
            Reflex.setInstanceObject(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "id"),
                    int.class, TMOE_SETTINGS_ITEM_ID);
            Reflex.setInstanceObject(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "iconResId"),
                    int.class, R.drawable.ic_setting_hex_outline_24);
            Reflex.setInstanceObject(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "text"),
                    CharSequence.class, text);
            Reflex.setInstanceObject(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "subtext"),
                    CharSequence.class, null);
            Reflex.setInstanceObject(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "textValue"),
                    CharSequence.class, null);
            Reflex.setInstanceObject(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "longValue"),
                    long.class, ((long) SETTINGS_ACTIVITY_ICON_COLOR_BOTTOM << 32)
                            | (SETTINGS_ACTIVITY_ICON_COLOR_TOP & 0xFFFFFFFFL));
            return item;
        } catch (Throwable e) {
            Utils.loge(e);
            return null;
        }
    }

    private static int findSettingsActivityLanguageItemIndex(@NonNull ArrayList<?> items) {
        for (int i = 0; i < items.size(); i++) {
            if (getSettingsActivityItemId(items.get(i)) == SETTINGS_ACTIVITY_LANGUAGE_ITEM_ID) {
                return i;
            }
        }
        return -1;
    }

    private static boolean containsSettingsActivityItem(@NonNull ArrayList<?> items, int itemId) {
        for (Object item : items) {
            if (getSettingsActivityItemId(item) == itemId) {
                return true;
            }
        }
        return false;
    }

    private static int getSettingsActivityItemId(Object item) {
        Object id = item == null ? null
                : Reflex.getInstanceObjectOrNull(item, TgDeobf.fn("org.telegram.ui.Components.UItem", "id"));
        return id instanceof Number ? ((Number) id).intValue() : Integer.MIN_VALUE;
    }
}
