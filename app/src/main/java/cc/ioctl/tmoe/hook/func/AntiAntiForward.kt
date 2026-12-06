package cc.ioctl.tmoe.hook.func

import cc.ioctl.tmoe.base.annotation.FunctionHookEntry
import cc.ioctl.tmoe.hook.base.CommonDynamicHook
import cc.ioctl.tmoe.util.deobf.TgDeobf
import com.github.kyuubiran.ezxhelper.utils.findAllMethods
import com.github.kyuubiran.ezxhelper.utils.findMethod
import com.github.kyuubiran.ezxhelper.utils.hookBefore
import com.github.kyuubiran.ezxhelper.utils.tryOrFalse

@FunctionHookEntry
object AntiAntiForward : CommonDynamicHook() {
    override fun initOnce(): Boolean = tryOrFalse {
        findMethod("org.telegram.messenger.MessageObject") {
            name == TgDeobf.mn("org.telegram.messenger.MessageObject", "canForwardMessage")
        }.hookBefore {
            if (isEnabled) it.result = true
        }
        findAllMethods("org.telegram.messenger.MessageObject") {
            name == TgDeobf.mn("org.telegram.messenger.MessageObject", "isSecretMedia")
        }.hookBefore {
            if (isEnabled) it.result = false
        }
        // obfuscated builds: isChatNoForwards(TLRPC.Chat) and isPeerNoForwards(long)
        // are renamed separately, hook every variant we know about
        findAllMethods("org.telegram.messenger.MessagesController") {
            name == TgDeobf.mn("org.telegram.messenger.MessagesController", "isChatNoForwards")
                    || name == TgDeobf.mn("org.telegram.messenger.MessagesController", "isPeerNoForwards")
        }.hookBefore {
            if (isEnabled) it.result = false
        }
    }
}
