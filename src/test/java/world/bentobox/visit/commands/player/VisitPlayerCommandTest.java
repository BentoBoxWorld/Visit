package world.bentobox.visit.commands.player;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import world.bentobox.bentobox.api.commands.CompositeCommand;
import world.bentobox.bentobox.api.user.User;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.util.Util;
import world.bentobox.visit.CommonTestSetup;
import world.bentobox.visit.VisitAddon;
import world.bentobox.visit.configs.Settings;
import world.bentobox.visit.managers.VisitAddonManager;

/**
 * Tests which island {@link VisitPlayerCommand} picks when the owner has more than one.
 */
class VisitPlayerCommandTest extends CommonTestSetup {

    @Mock
    private VisitAddon addon;
    @Mock
    private VisitAddonManager addonManager;
    @Mock
    private CompositeCommand parent;

    private final UUID owner = UUID.randomUUID();
    private Island primary;
    private Island second;
    private User user;
    private VisitPlayerCommand command;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        Settings settings = mock(Settings.class);
        when(settings.getPlayerMainCommand()).thenReturn("visit");
        when(settings.getPlayerConfigureCommand()).thenReturn("configure");
        when(settings.getPlayerSetLocationCommand()).thenReturn("setlocation");
        when(addon.getSettings()).thenReturn(settings);
        when(addon.getPlugin()).thenReturn(plugin);
        when(addon.getIslands()).thenReturn(im);
        when(addon.getAddonManager()).thenReturn(addonManager);
        when(parent.getAddon()).thenReturn(addon);
        when(parent.getWorld()).thenReturn(world);

        mockedUtil.when(() -> Util.getUUID(owner.toString())).thenReturn(owner);
        primary = mock(Island.class);
        second = mock(Island.class);
        when(primary.getUniqueId()).thenReturn("first-id");
        when(second.getUniqueId()).thenReturn("second-id");
        when(im.getIsland(world, owner)).thenReturn(primary);
        when(im.getIslands(world, owner)).thenReturn(List.of(primary, second));
        when(addonManager.preprocessTeleportation(any(), any(), eq(false))).thenReturn(true);

        user = User.getInstance(mockPlayer);
        command = new VisitPlayerCommand(addon, parent);
    }

    @Override
    @AfterEach
    public void tearDown() throws Exception {
        super.tearDown();
    }

    @Test
    void testCanExecuteUsesClickedIsland() {
        assertTrue(command.canExecute(user, "visit", List.of(owner.toString(), "bypass", "second-id")));
        verify(addonManager).preprocessTeleportation(user, second, false);
    }

    @Test
    void testCanExecuteWithoutIslandIdUsesPrimaryIsland() {
        assertTrue(command.canExecute(user, "visit", List.of(owner.toString(), "bypass")));
        verify(addonManager).preprocessTeleportation(user, primary, false);
    }

    @Test
    void testCanExecuteUnknownIslandIdUsesPrimaryIsland() {
        assertTrue(command.canExecute(user, "visit", List.of(owner.toString(), "bypass", "someone-elses-id")));
        verify(addonManager).preprocessTeleportation(user, primary, false);
    }
}
