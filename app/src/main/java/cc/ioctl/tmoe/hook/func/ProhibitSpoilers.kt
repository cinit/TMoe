package cc.ioctl.tmoe.hook.func

import cc.ioctl.tmoe.base.annotation.FunctionHookEntry
import cc.ioctl.tmoe.hook.base.CommonDynamicHook
import cc.ioctl.tmoe.util.Initiator
import cc.ioctl.tmoe.util.deobf.TgDeobf
import com.github.kyuubiran.ezxhelper.utils.findAllMethods
import com.github.kyuubiran.ezxhelper.utils.findMethod
import com.github.kyuubiran.ezxhelper.utils.hookBefore
import com.github.kyuubiran.ezxhelper.utils.tryOrLogFalse
import java.lang.reflect.Modifier

@FunctionHookEntry
object ProhibitSpoilers : CommonDynamicHook() {
    override fun initOnce(): Boolean = tryOrLogFalse {

        // Text spoilers: every addSpoilers(...) overload takes a SpoilerEffect pool
        // (java.util.Stack) as one of its trailing parameters — no other static void
        // method on SpoilerEffect does, which keeps this stable across the rename
        // (13.4.4 obfuscated: SpoilerEffect=wja, addSpoilers=a/b/c). Short-circuiting
        // them leaves block.spoilers empty, and renderWithRipple then draws the
        // plain text layout itself.
        // Package name differed between versions (spoilers / Spoilers).
        val kSpoilerEffect = Initiator.load("org.telegram.ui.Components.Spoilers.SpoilerEffect")
                ?: Initiator.load("org.telegram.ui.Components.spoilers.SpoilerEffect")
        if (kSpoilerEffect != null) {
            findAllMethods(kSpoilerEffect) {
                Modifier.isStatic(modifiers)
                        && returnType == Void.TYPE
                        && parameterTypes.any { it == java.util.Stack::class.java }
            }.hookBefore {
                if (isEnabled) it.result = null
            }
        }

        // Media spoilers (photos/videos)
        findMethod("org.telegram.messenger.MessageObject") {
            name == TgDeobf.mn("org.telegram.messenger.MessageObject", "hasMediaSpoilers")
        }.hookBefore {
            if (isEnabled) it.result = false
        }


    }
}
