-- Ateliers de forgemagie (absents des scripts d'origine).
local ateliers = {
    [AxeSmithmagusJob]    = {115},
    [DaggerSmithmagusJob] = {1},
    [HammerSmithmagusJob] = {116},
    [SwordSmithmagusJob]  = {113},
    [ShovelSmithmagusJob] = {117},
    [StaffCarvmagusJob]   = {120},
    [WandCarvmagusJob]    = {119},
    [BowCarvmagusJob]     = {118},
    [CostumagusJob]       = {165, 166, 167},
    [ShoemagusJob]        = {163, 164},
    [JewelmagusJob]       = {169, 168},
}

for jobID, skills in pairs(ateliers) do
    for _, skillID in ipairs(skills) do
        if not SKILLS[skillID] then
            local base = ingredientsForCraftJob(jobID)
            registerCraftSkill(skillID, {jobID = jobID}, function(p) return math.floor(base(p)) end)
        end
    end
end
