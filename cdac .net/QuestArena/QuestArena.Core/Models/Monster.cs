namespace QuestArena.Core.Models;

/// <summary>
/// Represents an enemy monster in QuestArena.
/// Demonstrates Object Initializers, auto-properties, and computed readonly properties.
/// </summary>
public class Monster
{
    private int _maxHp = 50;
    private int _hp = 50;

    public required string Name { get; set; }

    public int MaxHp
    {
        get => _maxHp;
        init
        {
            _maxHp = Math.Max(1, value);
            _hp = _maxHp;
        }
    }

    public int Hp
    {
        get => _hp;
        set => _hp = Math.Clamp(value, 0, MaxHp);
    }

    public int AttackPower { get; set; } = 10;

    // Readonly computed property (getter-only)
    public bool IsAlive => Hp > 0;

    public void TakeDamage(int amount)
    {
        if (amount < 0) return;
        Hp -= amount;
    }
}
