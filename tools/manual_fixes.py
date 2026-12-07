"""Hand-written repairs for the decompiler typing slips that the automatic passes cannot decide.

Each entry: (file relative to src root, regex, replacement, expected match count).
Applied after polish.py and compile_fix.py.  usage: manual_fixes.py <src-root>
"""
import os, re, sys

PLAYER_SLIM = ('new net.minecraft.client.render.entity.model.EntityModelLayer('
               'net.minecraft.util.Identifier.ofVanilla("player_slim"), "main")')

FIXES = [
    # yarn 1.21.11+build.6 maps two EntityModelLayers fields to PLAYER_SLIM; use the vanilla layer value directly
    ('com/larpclient/AccountWalkOnAnimation.java', r'EntityModelLayers\.PLAYER_SLIM', PLAYER_SLIM, 1),
    ('com/larpclient/KillAnimationModel.java', r'EntityModelLayers\.PLAYER_SLIM', PLAYER_SLIM, 1),
    # lambda parameters typed as Object
    ('com/larpclient/ActivityCollector.java', r'(?:\(AuthException\) )+PlatformService\.toAuthException\(arg\)',
     'PlatformService.toAuthException((Throwable) arg)', 1),
    ('com/larpclient/PlatformService.java', r'toAuthException\(arg7\)', 'toAuthException((Throwable) arg7)', 1),
    ('com/larpclient/PlatformOrigin.java', r'toAuthException\(arg4\)', 'toAuthException((Throwable) arg4)', 1),
    ('com/larpclient/ModuleConfigCodec.java', r'\(arg2, arg3\) -> arg2\.setValue\(arg3\)', '(arg2, arg3) -> ((Setting) arg2).setValue(arg3)', 1),
    # boolean materialised as byte / int
    ('com/larpclient/AutoTunnel.java', r'if \(b != this\.flag2\) \{', 'if ((b != 0) != this.flag2) {', 1),
    ('com/larpclient/module/Aura.java', r'int i10 = PlayerRaycast\.', 'boolean i10 = PlayerRaycast.', 1),
    # undeclared synthetic locals emitted by the decompiler
    ('com/larpclient/BladeGeometry.java', r'emitGlint\(var36,', 'emitGlint(snapshot2,', 2),
    ('com/larpclient/InterfaceSettingsPanel.java', r'var7\.flag2', 'clientPreferences.flag2', 1),
    ('com/larpclient/update/UpdateService.java', r'\bvar2xx\b', 'receipt2', 5),
    # raw generic owner types
    ('com/larpclient/BladeGeometry.java', r'PlayerEntityModel playerEntityModel = playerEntityRenderer\.getModel\(\);',
     'PlayerEntityModel playerEntityModel = (PlayerEntityModel) playerEntityRenderer.getModel();', 1),
    ('com/larpclient/mixin/HeldItemRendererRenderItemMixin.java', r'(playerEntityRenderer2?)\.getModel\(\)\.(rightArm|leftArm)',
     r'((net.minecraft.client.render.entity.model.PlayerEntityModel) \1.getModel()).\2', 2),
    # same name re-declared in a nested scope
    ('com/larpclient/ColoredGeometryPipeline.java', r'float text5 = \(float\)Math\.cos\(f37\);', 'float cos = (float)Math.cos(f37);', 1),
    ('com/larpclient/ColoredGeometryPipeline.java', r'f50 \* text5 - f52', 'f50 * cos - f52', 1),
    ('com/larpclient/ColoredGeometryPipeline.java', r'f52 \* text5;', 'f52 * cos;', 1),
    ('com/larpclient/CrystalChams.java', r'for \(int text2 = -1; text2 <= 1; text2 \+= 2\)', 'for (int side = -1; side <= 1; side += 2)', 1),
    ('com/larpclient/CrystalChams.java', r'= text2 \* 0\.3;', '= side * 0.3;', 1),
    # misc
    ('com/larpclient/GuiTheme.java', r'\n(\s*)look = this\.look;', r'\n\1GuiTheme.look = this.look;', 1),
    ('com/larpclient/DesktopMediaPlatform.java',
     r'return \(DesktopMediaPlatform\)\(text\.contains\("windows"\) \? new WindowsMediaSessions\(\) : \(\) -> \{',
     'if (text.contains("windows")) {\n            return new WindowsMediaSessions();\n         }\n         return (DesktopMediaPlatform) () -> {', 1),
    ('com/larpclient/DesktopMediaPlatform.java', r'desktop apps"\);\n(\s*)\}\);', r'desktop apps");\n\1};', 1),
    ('com/larpclient/FakeSpawnerController.java', r'return \(Collection<MobSpawnerBlockEntity>\)\(list4 == null \? List\.of\(\) : list4\);',
     'return list4 == null ? List.of() : (Collection<MobSpawnerBlockEntity>) (Collection<?>) list4;', 1),
    ('com/larpclient/mixin/ChatScreenMixin.java', r'this\.getClass\(\) == ChatScreen\.class', '(Object) this.getClass() == ChatScreen.class', 1),
    ('com/larpclient/mixin/fakespawner/ClientPlayNetworkHandlerOnItemPickupAnimationMixin.java', r'entry\.getKey\(\) == -1', '(Integer) entry.getKey() == -1', 1),
    ('com/larpclient/module/TargetSelector.java', r'comparingDouble\(entity -> ', 'comparingDouble((LivingEntity entity) -> ', 1),
    ('com/larpclient/module/AutoAnchor.java', r'comparingDouble\(entity -> ', 'comparingDouble((net.minecraft.entity.Entity entity) -> ', 1),
    ('com/larpclient/module/AutoCart.java', r'comparingDouble\(entity -> ', 'comparingDouble((net.minecraft.entity.Entity entity) -> ', 1),
    ('com/larpclient/module/AutoCrystal.java', r'comparingDouble\(entity -> ', 'comparingDouble((net.minecraft.entity.Entity entity) -> ', 1),
    ('com/larpclient/module/AutoTrap.java', r'Comparator\.comparingInt\(Vec3i::getY\)', 'Comparator.<BlockPos>comparingInt(Vec3i::getY)', 2),
    # image reassigned before the main-thread callback captures it
    ('com/larpclient/AppearanceAssets.java', r'(?s)(\n(\s*)MinecraftClient\.getInstance\(\)\.execute\(\(\) -> \{\n\s*if \(l7 != ATOMIC_LONG\.get\(\)\) \{)(.*?)(text = "Appearance saved";)',
     lambda m: '\n' + m.group(2) + 'final NativeImage capeImage = nativeImage2;' + m.group(1) + m.group(3).replace('nativeImage2', 'capeImage') + m.group(4), 1),
    ('com/larpclient/module/Backtrack.java', r'NetworkThreadUtils\.forceMainThread\(packet2,', 'NetworkThreadUtils.forceMainThread((Packet) packet2,', 1),
    ('com/larpclient/module/Removals.java', r'\.stream\(\)\.map\(this\.booleanSettingByString::get\)', '.stream().<Setting<?>>map(this.booleanSettingByString::get)', 2),
    ('com/larpclient/ProxySessionJoin.java', r'statusBody2 = await\(', 'statusBody2 = (ProxySessionJoin.StatusBody) await(', 1),
    ('com/larpclient/SahurArticulation.java', r'int i16 = (?:\(int\) )+is\[\(\(Set\)list2\.get\(i14\)\)\.iterator\(\)\.next\(\)\];',
     'int i16 = is[(Integer) ((Set) list2.get(i14)).iterator().next()];', 1),
    ('com/larpclient/SahurArticulation.java', r'fs2\[map2\.get\(snapshot210\) \* 5', 'fs2[(Integer) map2.get(snapshot210) * 5', 1),
    # loop variable hoisted out of a do/while by the decompiler, then captured by lambdas
    ('com/larpclient/ModuleSettingsPanel.java', r'(?s)(\n(\s*)advanced = \(ControlSettings\.Advanced\)it\.next\(\);)(.*?)(\} while \(!this\.stringSet\.contains\(advanced\.title\(\)\)\);)',
     lambda m: m.group(1) + '\n' + m.group(2) + 'final ControlSettings.Advanced current = advanced;' + m.group(3).replace('advanced.', 'current.') + m.group(4), 1),
    ('com/larpclient/ModuleSettingsPanel.java', r'(\n(\s*))this\.(\w+)\(new SectionHeaderWidget\(advanced\.title\(\), \(\) -> advanced\.settings\(\)',
     r'\1final ControlSettings.Advanced shown = advanced;\1this.\3(new SectionHeaderWidget(shown.title(), () -> shown.settings()', 1),
    # parameter reassigned before being captured
    ('com/larpclient/HudSdfAtlas.java', r'(\n(\s*)int i6 = layout\(atlasInfo3, text6, \(float\)d4, \(float\)d5, \(float\)d6, fs, \(arg2, arg\) -> \{\s*drawFallback\(context, arg2, arg, d5, d6, )i5\)',
     r'\n\2final int color = i5;\1color)', 1),
]

def main(root):
    bad = 0
    for rel, pat, rep, expected in FIXES:
        path = os.path.join(root, rel)
        src = open(path, encoding='utf-8').read()
        new, n = re.subn(pat, rep, src)
        if n != expected:
            print(f'!! {rel}: {pat!r} matched {n}, expected {expected}')
            bad += 1
        if n:
            open(path, 'w', encoding='utf-8').write(new)
    print('manual fixes applied,', bad, 'mismatches')


if __name__ == '__main__':
    main(sys.argv[1])
